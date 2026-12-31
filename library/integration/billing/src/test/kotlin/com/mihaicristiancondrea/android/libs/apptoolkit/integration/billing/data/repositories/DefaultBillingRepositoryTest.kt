/*
 * Copyright (©) 2026 Mihai-Cristian Condrea
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.repositories

import android.app.Activity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.BillingCallResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.BillingRetryStrategy
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.PurchaseEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.PurchaseResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.remote.BillingRemoteDataSource
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.coroutines.CoroutineContext
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultBillingRepositoryTest {

    @Test
    fun `queryProductDetails with empty or blank IDs emits an empty map without querying remote`() =
        runTest {
            val harness = createHarness()
            try {
                harness.repository.queryProductDetails(productIds = listOf("", "   "))

                assertEquals(emptyMap<String, ProductDetails>(), harness.repository.productDetails.first())
                assertTrue(harness.remote.productQueries.isEmpty())
            } finally {
                harness.repository.close()
            }
        }

    @Test
    fun `queryProductDetails resolves all INAPP IDs without issuing a SUBS query`() = runTest {
        val harness = createHarness()
        val product: ProductDetails = mockInAppProduct(productId = "donation_low")
        harness.remote.onQueryProductDetails = { productIds, productType ->
            assertEquals(BillingClient.ProductType.INAPP, productType)
            assertEquals(listOf("donation_low"), productIds)
            BillingCallResult(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                data = listOf(product),
            )
        }
        try {
            harness.repository.queryProductDetails(productIds = listOf("donation_low", "donation_low"))

            assertEquals(mapOf("donation_low" to product), harness.repository.productDetails.first())
            assertEquals(1, harness.remote.productQueries.size)
            assertEquals(BillingClient.ProductType.INAPP, harness.remote.productQueries.single().second)
        } finally {
            harness.repository.close()
        }
    }

    @Test
    fun `queryProductDetails queries SUBS only for IDs not resolved by INAPP and merges both`() =
        runTest {
            val harness = createHarness()
            val inAppProduct: ProductDetails = mockInAppProduct(productId = "donation_low")
            val subProduct: ProductDetails = mockSubProduct(productId = "sub_monthly")
            harness.remote.onQueryProductDetails = { productIds, productType ->
                when (productType) {
                    BillingClient.ProductType.INAPP -> BillingCallResult(
                        billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                        data = listOf(inAppProduct),
                    )

                    BillingClient.ProductType.SUBS -> {
                        assertEquals(listOf("sub_monthly"), productIds)
                        BillingCallResult(
                            billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                            data = listOf(subProduct),
                        )
                    }

                    else -> error("Unexpected product type $productType")
                }
            }
            try {
                harness.repository.queryProductDetails(
                    productIds = listOf("donation_low", "sub_monthly"),
                )

                assertEquals(
                    mapOf("donation_low" to inAppProduct, "sub_monthly" to subProduct),
                    harness.repository.productDetails.first(),
                )
                assertEquals(
                    listOf(
                        listOf("donation_low", "sub_monthly") to BillingClient.ProductType.INAPP,
                        listOf("sub_monthly") to BillingClient.ProductType.SUBS,
                    ),
                    harness.remote.productQueries,
                )
            } finally {
                harness.repository.close()
            }
        }

    @Test
    fun `queryProductDetails ignores FEATURE_NOT_SUPPORTED on SUBS fallback and publishes INAPP products`() =
        runTest {
            val harness = createHarness()
            val inAppProduct: ProductDetails = mockInAppProduct(productId = "donation_low")
            harness.remote.onQueryProductDetails = { _, productType ->
                when (productType) {
                    BillingClient.ProductType.INAPP -> BillingCallResult(
                        billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                        data = listOf(inAppProduct),
                    )

                    else -> BillingCallResult(
                        billingResult = billingResult(code = BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED),
                        data = emptyList(),
                    )
                }
            }
            val results = mutableListOf<PurchaseResult>()
            val collector = launch { harness.repository.purchaseResult.collect(results::add) }
            advanceUntilIdle()
            try {
                harness.repository.queryProductDetails(productIds = listOf("donation_low", "sub_monthly"))
                advanceUntilIdle()

                assertEquals(mapOf("donation_low" to inAppProduct), harness.repository.productDetails.first())
                assertTrue(results.isEmpty())
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    @Test
    fun `queryProductDetails emits failure when INAPP query fails`() = runTest {
        val harness = createHarness()
        harness.remote.onQueryProductDetails = { _, _ ->
            BillingCallResult(
                billingResult = billingResult(
                    code = BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
                    debugMessage = "Play Store disabled",
                ),
                data = emptyList(),
            )
        }
        val results = mutableListOf<PurchaseResult>()
        val collector = launch { harness.repository.purchaseResult.collect(results::add) }
        advanceUntilIdle()
        try {
            harness.repository.queryProductDetails(productIds = listOf("donation_low"))
            advanceUntilIdle()

            assertEquals(1, harness.remote.productQueries.size)
            val failure = assertIs<PurchaseResult.Failed>(results.single())
            assertEquals(PurchaseResult.Failed.Reason.BILLING_UNAVAILABLE, failure.reason)
            assertEquals("Play Store disabled", failure.debugMessage)
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    @Test
    fun `one time donation purchase is consumed once even when reported twice`() = runTest {
        val harness = createHarness()
        val purchase: Purchase = mockPurchase(
            token = "token-inapp-1",
            products = listOf("donation_low"),
        )
        harness.remote.onQueryPurchases = { _ ->
            BillingCallResult(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                data = listOf(purchase),
            )
        }
        val results = mutableListOf<PurchaseResult>()
        val collector = launch { harness.repository.purchaseResult.collect(results::add) }
        advanceUntilIdle()
        try {
            harness.remote.emitPurchaseUpdate(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                purchases = listOf(purchase),
            )
            harness.remote.emitPurchaseUpdate(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                purchases = listOf(purchase),
            )
            advanceUntilIdle()

            assertEquals(listOf("token-inapp-1"), harness.remote.consumedTokens)
            assertTrue(harness.remote.acknowledgedTokens.isEmpty())
            assertEquals(listOf(PurchaseResult.Success), results)
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    @Test
    fun `failed settlement releases purchase token so a later pass can retry`() = runTest {
        val harness = createHarness()
        val purchase: Purchase = mockPurchase(
            token = "token-retry-1",
            products = listOf("donation_low"),
        )
        var attempts = 0
        harness.remote.onConsumePurchase = {
            attempts++
            if (attempts == 1) {
                BillingCallResult(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.NETWORK_ERROR),
                    data = Unit,
                )
            } else {
                BillingCallResult(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                    data = Unit,
                )
            }
        }
        harness.remote.onQueryPurchases = { productType ->
            BillingCallResult(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                data = if (productType == BillingClient.ProductType.INAPP) listOf(purchase) else emptyList(),
            )
        }
        val results = mutableListOf<PurchaseResult>()
        val collector = launch { harness.repository.purchaseResult.collect(results::add) }
        advanceUntilIdle()
        try {
            harness.repository.processPastPurchases()
            advanceUntilIdle()
            harness.repository.processPastPurchases()
            advanceUntilIdle()

            assertEquals(2, attempts)
            assertIs<PurchaseResult.Failed>(results[0])
            assertEquals(PurchaseResult.Success, results[1])
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    @Test
    fun `subscription purchase launched through repository is acknowledged instead of consumed`() =
        runTest {
            val harness = createHarness(isReady = true)
            val subDetails: ProductDetails = mockSubProduct()
            val results = mutableListOf<PurchaseResult>()
            val collector = launch { harness.repository.purchaseResult.collect(results::add) }
            advanceUntilIdle()
            try {
                harness.repository.launchSubscriptionFlow(
                    activity = validActivity(),
                    details = subDetails,
                )
                advanceUntilIdle()

                val purchase: Purchase = mockPurchase(
                    token = "token-sub-1",
                    products = listOf("sub_monthly"),
                )
                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                    purchases = listOf(purchase),
                )
                advanceUntilIdle()

                assertEquals(listOf("token-sub-1"), harness.remote.acknowledgedTokens)
                assertTrue(harness.remote.consumedTokens.isEmpty())
                assertEquals(listOf(PurchaseResult.Success), results)
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    @Test
    fun `launchInAppDonationFlow rejects an invalid activity without calling remote`() = runTest {
        val harness = createHarness(isReady = true)
        val finishingActivity: Activity = validActivity(isFinishing = true)
        val details: ProductDetails = mockInAppProduct()
        val results = mutableListOf<PurchaseResult>()
        val collector = launch { harness.repository.purchaseResult.collect(results::add) }
        advanceUntilIdle()
        try {
            harness.repository.launchInAppDonationFlow(activity = finishingActivity, details = details)
            advanceUntilIdle()

            assertTrue(harness.remote.launchedFlows.isEmpty())
            assertIs<PurchaseResult.Failed>(results.single())
            assertTrue(
                harness.diagnostics.breadcrumbs.any { (message, _) ->
                    message == "Billing flow skipped: invalid activity"
                },
            )
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    @Test
    fun `launchInAppDonationFlow resolves offer token from oneTimePurchaseOfferDetailsList`() =
        runTest {
            val harness = createHarness(isReady = true)
            val offer: ProductDetails.OneTimePurchaseOfferDetails = mockk(relaxed = true) {
                every { offerToken } returns "one-time-list-token"
            }
            val details: ProductDetails = mockk(relaxed = true) {
                every { productId } returns "donation_list"
                every { oneTimePurchaseOfferDetails } returns null
                every { oneTimePurchaseOfferDetailsList } returns listOf(offer)
            }
            try {
                harness.repository.launchInAppDonationFlow(activity = validActivity(), details = details)
                advanceUntilIdle()

                assertEquals(1, harness.remote.launchedFlows.size)
                assertEquals("one-time-list-token", harness.remote.launchedFlows.single().offerToken)
                val launchCrumb = harness.diagnostics.breadcrumbs.single { (message, _) ->
                    message == "Billing flow launch"
                }
                assertEquals("true", launchCrumb.second["offerTokenProvided"])
                assertEquals("one-time-list-token".length.toString(), launchCrumb.second["offerTokenLength"])
            } finally {
                harness.repository.close()
            }
        }

    @Test
    fun `launchSubscriptionFlow rejects a missing offer token before calling remote`() = runTest {
        val harness = createHarness(isReady = true)
        val details: ProductDetails = mockk(relaxed = true) {
            every { productId } returns "sub_no_offer"
            every { subscriptionOfferDetails } returns emptyList()
        }
        val results = mutableListOf<PurchaseResult>()
        val collector = launch { harness.repository.purchaseResult.collect(results::add) }
        advanceUntilIdle()
        try {
            harness.repository.launchSubscriptionFlow(activity = validActivity(), details = details)
            advanceUntilIdle()

            assertTrue(harness.remote.launchedFlows.isEmpty())
            assertIs<PurchaseResult.Failed>(results.single())
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    @Test
    fun `launchInAppDonationFlow skips launch when activity becomes invalid during reconnect`() =
        runTest {
            val harness = createHarness(isReady = false)
            var isFinishingFlag = false
            val activity: Activity = mockk(relaxed = true) {
                every { isFinishing } answers { isFinishingFlag }
                every { isDestroyed } returns false
                every { isChangingConfigurations } returns false
            }
            val reconnectGate = CompletableDeferred<BillingResult>()
            harness.remote.onEnsureConnected = { reconnectGate.await() }
            val results = mutableListOf<PurchaseResult>()
            val collector = launch { harness.repository.purchaseResult.collect(results::add) }
            advanceUntilIdle()
            try {
                harness.repository.launchInAppDonationFlow(
                    activity = activity,
                    details = mockInAppProduct(),
                )
                advanceUntilIdle()

                isFinishingFlag = true
                harness.remote.ready = true
                reconnectGate.complete(billingResult(code = BillingClient.BillingResponseCode.OK))
                advanceUntilIdle()

                assertTrue(harness.remote.launchedFlows.isEmpty())
                assertIs<PurchaseResult.Failed>(results.single())
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    @Test
    fun `launchInAppDonationFlow skips launch when activity leaves RESUMED state during reconnect`() =
        runTest {
            val harness = createHarness(isReady = false)
            var currentState = Lifecycle.State.RESUMED
            val lifecycle: Lifecycle = mockk {
                every { this@mockk.currentState } answers { currentState }
            }
            val activity: Activity = mockk<Activity>(
                moreInterfaces = arrayOf(LifecycleOwner::class),
                relaxed = true,
            ) {
                every { isFinishing } returns false
                every { isDestroyed } returns false
                every { isChangingConfigurations } returns false
                every { (this@mockk as LifecycleOwner).lifecycle } returns lifecycle
            }
            val reconnectGate = CompletableDeferred<BillingResult>()
            harness.remote.onEnsureConnected = { reconnectGate.await() }
            val results = mutableListOf<PurchaseResult>()
            val collector = launch { harness.repository.purchaseResult.collect(results::add) }
            advanceUntilIdle()
            try {
                harness.repository.launchInAppDonationFlow(
                    activity = activity,
                    details = mockInAppProduct(),
                )
                advanceUntilIdle()

                currentState = Lifecycle.State.STARTED
                harness.remote.ready = true
                reconnectGate.complete(billingResult(code = BillingClient.BillingResponseCode.OK))
                advanceUntilIdle()

                assertTrue(harness.remote.launchedFlows.isEmpty())
                val failure = assertIs<PurchaseResult.Failed>(results.single())
                assertEquals(PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE, failure.reason)
                assertTrue(
                    harness.diagnostics.breadcrumbs.any { (message, _) ->
                        message == "Billing flow skipped: invalid activity"
                    },
                )
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    @Test
    fun `launchInAppDonationFlow runs billing launch on dispatchers main`() = runTest {
        val harness = createHarness(isReady = true)
        var launchedOnMain = false
        harness.remote.onLaunchBillingFlow = { _, _, _ ->
            launchedOnMain = harness.mainDispatcher.isExecuting
            billingResult(code = BillingClient.BillingResponseCode.OK)
        }
        try {
            harness.repository.launchInAppDonationFlow(
                activity = validActivity(),
                details = mockInAppProduct(),
            )
            advanceUntilIdle()

            assertTrue(launchedOnMain)
            assertEquals(1, harness.remote.launchedFlows.size)
        } finally {
            harness.repository.close()
        }
    }

    @Test
    fun `concurrent purchase launch for another product does not overwrite active attribution`() =
        runTest {
            val harness = createHarness(isReady = false)
            val reconnectGate = CompletableDeferred<BillingResult>()
            harness.remote.onEnsureConnected = { reconnectGate.await() }
            val events = mutableListOf<PurchaseEvent>()
            val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
            advanceUntilIdle()
            try {
                val firstProduct = mockInAppProduct(productId = "donation_low")
                val secondProduct = mockInAppProduct(productId = "donation_high")
                val activity = validActivity()

                harness.repository.launchInAppDonationFlow(activity = activity, details = firstProduct)
                harness.repository.launchInAppDonationFlow(activity = activity, details = secondProduct)
                advanceUntilIdle()

                assertEquals(
                    listOf(
                        PurchaseEvent(
                            result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                            productIds = listOf("donation_high"),
                        ),
                    ),
                    events,
                )

                harness.remote.ready = true
                reconnectGate.complete(billingResult(code = BillingClient.BillingResponseCode.OK))
                advanceUntilIdle()

                assertEquals(listOf("donation_low"), harness.remote.launchedFlows.map { it.productId })

                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.USER_CANCELED),
                    purchases = null,
                )
                advanceUntilIdle()

                assertEquals(
                    PurchaseEvent(
                        result = PurchaseResult.UserCancelled,
                        productIds = listOf("donation_low"),
                    ),
                    events.last(),
                )
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    @Test
    fun `duplicate concurrent launch for the same active product is ignored quietly`() = runTest {
        val harness = createHarness(isReady = true)
        val events = mutableListOf<PurchaseEvent>()
        val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
        advanceUntilIdle()
        try {
            val product = mockInAppProduct(productId = "donation_low")
            val activity = validActivity()

            harness.repository.launchInAppDonationFlow(activity = activity, details = product)
            harness.repository.launchInAppDonationFlow(activity = activity, details = product)
            advanceUntilIdle()

            assertEquals(1, harness.remote.launchedFlows.size)
            assertTrue(events.isEmpty())
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    @Test
    fun `retryable purchase update error emits failure when no unsettled purchase is found`() =
        runTest {
            val harness = createHarness()
            val results = mutableListOf<PurchaseResult>()
            val collector = launch { harness.repository.purchaseResult.collect(results::add) }
            advanceUntilIdle()
            try {
                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(
                        code = BillingClient.BillingResponseCode.NETWORK_ERROR,
                        debugMessage = "Offline",
                    ),
                    purchases = null,
                )
                advanceUntilIdle()

                val failure = assertIs<PurchaseResult.Failed>(results.single())
                assertEquals(PurchaseResult.Failed.Reason.NETWORK, failure.reason)
                assertEquals("Offline", failure.debugMessage)
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    @Test
    fun `processPastPurchases ignores FEATURE_NOT_SUPPORTED for subscriptions`() = runTest {
        val harness = createHarness()
        harness.remote.onQueryPurchases = { productType ->
            if (productType == BillingClient.ProductType.INAPP) {
                BillingCallResult(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                    data = emptyList(),
                )
            } else {
                BillingCallResult(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED),
                    data = emptyList(),
                )
            }
        }
        val results = mutableListOf<PurchaseResult>()
        val collector = launch { harness.repository.purchaseResult.collect(results::add) }
        advanceUntilIdle()
        try {
            harness.repository.processPastPurchases()
            advanceUntilIdle()

            assertTrue(results.isEmpty())
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    @Test
    fun `already owned donation emits only its recovered success`() = runTest {
        val harness = createHarness()
        val purchase: Purchase = mockPurchase(
            token = "token-inapp-1",
            products = listOf("donation_low"),
        )
        harness.remote.onQueryPurchases = { _ ->
            BillingCallResult(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                data = listOf(purchase),
            )
        }
        val results = mutableListOf<PurchaseResult>()
        val collector = launch { harness.repository.purchaseResult.collect(results::add) }
        advanceUntilIdle()
        try {
            harness.repository.launchInAppDonationFlow(validActivity(), mockInAppProduct())
            advanceUntilIdle()

            harness.remote.emitPurchaseUpdate(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED),
                purchases = null,
            )
            advanceUntilIdle()
            assertEquals(listOf(PurchaseResult.Success), results)
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    @Test
    fun `a cancel is attributed to the launched product only once`() = runTest {
        val harness = createHarness(isReady = true)
        val events = mutableListOf<PurchaseEvent>()
        val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
        advanceUntilIdle()
        try {
            harness.repository.launchInAppDonationFlow(validActivity(), mockInAppProduct())
            advanceUntilIdle()

            harness.remote.emitPurchaseUpdate(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.USER_CANCELED),
                purchases = null,
            )
            harness.remote.emitPurchaseUpdate(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.USER_CANCELED),
                purchases = null,
            )
            advanceUntilIdle()

            assertEquals(
                listOf(
                    PurchaseEvent(PurchaseResult.UserCancelled, listOf("donation_low")),
                    PurchaseEvent(PurchaseResult.UserCancelled, emptyList()),
                ),
                events,
            )
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    /** The purchase was made elsewhere, so its type is unknown here and a typed query resolves it. */
    @Test
    fun `a successful callback for another product is settled and keeps the launch attribution`() =
        runTest {
            val harness = createHarness(isReady = true)
            val unrelated: Purchase = mockPurchase(token = "token-high", products = listOf("donation_high"))
            harness.remote.onQueryPurchases = { productType ->
                okPurchases(if (productType == BillingClient.ProductType.INAPP) listOf(unrelated) else emptyList())
            }
            val events = mutableListOf<PurchaseEvent>()
            val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
            advanceUntilIdle()
            try {
                harness.repository.launchInAppDonationFlow(validActivity(), mockInAppProduct("donation_low"))
                advanceUntilIdle()

                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                    purchases = listOf(unrelated),
                )
                advanceUntilIdle()
                assertEquals(listOf("token-high"), harness.remote.consumedTokens)
                assertEquals(listOf(PurchaseEvent(PurchaseResult.Success, listOf("donation_high"))), events)

                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.USER_CANCELED),
                    purchases = null,
                )
                advanceUntilIdle()
                assertEquals(PurchaseEvent(PurchaseResult.UserCancelled, listOf("donation_low")), events.last())
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    /** A stray cancel after the launch ended belongs to no product. */
    @Test
    fun `a successful callback for the launched product settles it and ends the attribution`() =
        runTest {
            val harness = createHarness(isReady = true)
            val purchase: Purchase = mockPurchase(token = "token-low", products = listOf("donation_low"))
            val events = mutableListOf<PurchaseEvent>()
            val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
            advanceUntilIdle()
            try {
                harness.repository.launchInAppDonationFlow(validActivity(), mockInAppProduct("donation_low"))
                advanceUntilIdle()

                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                    purchases = listOf(purchase),
                )
                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.USER_CANCELED),
                    purchases = null,
                )
                advanceUntilIdle()

                assertEquals(listOf("token-low"), harness.remote.consumedTokens)
                assertEquals(
                    listOf(
                        PurchaseEvent(PurchaseResult.Success, listOf("donation_low")),
                        PurchaseEvent(PurchaseResult.UserCancelled, emptyList()),
                    ),
                    events,
                )
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    /**
     * An update with only other products' purchases leaves the launch attributed.
     *
     * The launch is still in progress, so launching it again is ignored.
     */
    @Test
    fun `a callback with several purchases settles each and ends the attribution through the launched one`() =
        runTest {
            val harness = createHarness(isReady = true)
            val unrelated: Purchase = mockPurchase(token = "token-high", products = listOf("donation_high"))
            val pending: Purchase = mockPurchase(
                token = "token-mid",
                products = listOf("donation_mid"),
                state = Purchase.PurchaseState.PENDING,
            )
            val launched: Purchase = mockPurchase(token = "token-low", products = listOf("donation_low"))
            harness.remote.onQueryPurchases = { productType ->
                okPurchases(if (productType == BillingClient.ProductType.INAPP) listOf(unrelated) else emptyList())
            }
            val events = mutableListOf<PurchaseEvent>()
            val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
            advanceUntilIdle()
            try {
                harness.repository.launchInAppDonationFlow(validActivity(), mockInAppProduct("donation_low"))
                advanceUntilIdle()

                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                    purchases = listOf(unrelated, pending),
                )
                advanceUntilIdle()
                harness.repository.launchInAppDonationFlow(validActivity(), mockInAppProduct("donation_low"))
                advanceUntilIdle()
                assertEquals(1, harness.remote.launchedFlows.size)
                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                    purchases = listOf(pending, launched),
                )
                advanceUntilIdle()
                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.USER_CANCELED),
                    purchases = null,
                )
                advanceUntilIdle()

                assertEquals(setOf("token-high", "token-low"), harness.remote.consumedTokens.toSet())
                assertEquals(2, harness.remote.consumedTokens.size)
                assertEquals(
                    setOf(
                        PurchaseEvent(PurchaseResult.Success, listOf("donation_high")),
                        PurchaseEvent(PurchaseResult.Pending, listOf("donation_mid")),
                        PurchaseEvent(PurchaseResult.Success, listOf("donation_low")),
                    ),
                    events.dropLast(1).toSet(),
                )
                assertEquals(PurchaseEvent(PurchaseResult.UserCancelled, emptyList()), events.last())
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    /** The launch ended, so launching again is not refused as already in progress. */
    @Test
    fun `an empty successful callback ends the launch instead of leaving it in progress`() = runTest {
        val harness = createHarness(isReady = true)
        val events = mutableListOf<PurchaseEvent>()
        val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
        advanceUntilIdle()
        try {
            val product = mockInAppProduct("donation_low")
            harness.repository.launchInAppDonationFlow(validActivity(), product)
            advanceUntilIdle()

            harness.remote.emitPurchaseUpdate(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                purchases = emptyList(),
            )
            advanceUntilIdle()
            assertTrue(events.isEmpty())

            harness.repository.launchInAppDonationFlow(validActivity(), product)
            advanceUntilIdle()
            assertEquals(2, harness.remote.launchedFlows.size)
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    /**
     * Play's cancel ends the first attempt while its launch call has not returned yet.
     *
     * The first attempt's launch now fails, and its cleanup runs late.
     */
    @Test
    fun `a delayed cleanup of an earlier launch does not end a newer launch of the same product`() =
        runTest {
            val harness = createHarness(isReady = true)
            val firstLaunch = CompletableDeferred<BillingResult>()
            var launches = 0
            harness.remote.onLaunchBillingFlow = { _, _, _ ->
                launches++
                if (launches == 1) firstLaunch.await() else billingResult(code = BillingClient.BillingResponseCode.OK)
            }
            val events = mutableListOf<PurchaseEvent>()
            val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
            advanceUntilIdle()
            try {
                val product = mockInAppProduct("donation_low")
                harness.repository.launchInAppDonationFlow(validActivity(), product)
                advanceUntilIdle()

                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.USER_CANCELED),
                    purchases = null,
                )
                advanceUntilIdle()
                harness.repository.launchInAppDonationFlow(validActivity(), product)
                advanceUntilIdle()
                assertEquals(2, harness.remote.launchedFlows.size)

                firstLaunch.complete(billingResult(code = BillingClient.BillingResponseCode.ERROR))
                advanceUntilIdle()

                harness.remote.emitPurchaseUpdate(
                    billingResult = billingResult(code = BillingClient.BillingResponseCode.USER_CANCELED),
                    purchases = null,
                )
                advanceUntilIdle()
                assertEquals(PurchaseEvent(PurchaseResult.UserCancelled, listOf("donation_low")), events.last())
            } finally {
                collector.cancel()
                harness.repository.close()
            }
        }

    @Test
    fun `consecutive launches of the same product are each attributed`() = runTest {
        val harness = createHarness(isReady = true)
        val events = mutableListOf<PurchaseEvent>()
        val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
        advanceUntilIdle()
        try {
            val product = mockInAppProduct("donation_low")
            harness.repository.launchInAppDonationFlow(validActivity(), product)
            advanceUntilIdle()
            harness.remote.emitPurchaseUpdate(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                purchases = listOf(mockPurchase(token = "token-1", products = listOf("donation_low"))),
            )
            advanceUntilIdle()

            harness.repository.launchInAppDonationFlow(validActivity(), product)
            advanceUntilIdle()
            harness.remote.emitPurchaseUpdate(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.USER_CANCELED),
                purchases = null,
            )
            advanceUntilIdle()

            harness.repository.launchInAppDonationFlow(validActivity(), product)
            advanceUntilIdle()
            harness.remote.emitPurchaseUpdate(
                billingResult = billingResult(code = BillingClient.BillingResponseCode.OK),
                purchases = listOf(mockPurchase(token = "token-2", products = listOf("donation_low"))),
            )
            advanceUntilIdle()

            assertEquals(3, harness.remote.launchedFlows.size)
            assertEquals(listOf("token-1", "token-2"), harness.remote.consumedTokens)
            assertEquals(
                listOf(
                    PurchaseEvent(PurchaseResult.Success, listOf("donation_low")),
                    PurchaseEvent(PurchaseResult.UserCancelled, listOf("donation_low")),
                    PurchaseEvent(PurchaseResult.Success, listOf("donation_low")),
                ),
                events,
            )
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    /** A later reconnection finds the same purchase still listed and does not settle it twice. */
    @Test
    fun `a reconnection recovers purchases completed while billing was disconnected`() = runTest {
        val harness = createHarness(isReady = false)
        val purchase: Purchase = mockPurchase(token = "token-recovered", products = listOf("donation_low"))
        harness.remote.onQueryPurchases = { productType ->
            okPurchases(if (productType == BillingClient.ProductType.INAPP) listOf(purchase) else emptyList())
        }
        val events = mutableListOf<PurchaseEvent>()
        val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
        advanceUntilIdle()
        try {
            harness.remote.ready = true
            harness.remote.emitConnectionEvent(BillingRemoteDataSource.ConnectionEvent.Connected)
            advanceUntilIdle()
            harness.remote.emitConnectionEvent(BillingRemoteDataSource.ConnectionEvent.Connected)
            advanceUntilIdle()

            assertEquals(listOf("token-recovered"), harness.remote.consumedTokens)
            assertTrue(harness.remote.acknowledgedTokens.isEmpty())
            assertEquals(listOf(PurchaseEvent(PurchaseResult.Success, listOf("donation_low"))), events)
        } finally {
            collector.cancel()
            harness.repository.close()
        }
    }

    @Test
    fun `close is idempotent, closes remote data source once, and rejects subsequent launches`() =
        runTest {
            val harness = createHarness(isReady = true)
            val events = mutableListOf<PurchaseEvent>()
            val collector = launch { harness.repository.purchaseEvents.collect(events::add) }
            advanceUntilIdle()
            try {
                harness.repository.close()
                harness.repository.close()

                assertEquals(1, harness.remote.closeCount)

                harness.repository.launchInAppDonationFlow(validActivity(), mockInAppProduct())
                advanceUntilIdle()

                assertTrue(harness.remote.launchedFlows.isEmpty())
                assertEquals(
                    listOf(
                        PurchaseEvent(
                            result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                            productIds = listOf("donation_low"),
                        ),
                    ),
                    events,
                )
            } finally {
                collector.cancel()
            }
        }

    private fun TestScope.createHarness(isReady: Boolean = true): Harness {
        val baseDispatcher = StandardTestDispatcher(scheduler = testScheduler)
        val mainDispatcher = TrackingDispatcher(delegate = baseDispatcher)
        val dispatchers = object : DispatcherProvider {
            override val io: CoroutineDispatcher = baseDispatcher
            override val default: CoroutineDispatcher = baseDispatcher
            override val main: CoroutineDispatcher = mainDispatcher
            override val unconfined: CoroutineDispatcher = baseDispatcher
        }
        val diagnostics = RecordingDiagnosticsReporter()
        val remote = FakeBillingRemoteDataSource(ready = isReady)
        val repository = DefaultBillingRepository(
            remoteDataSource = remote,
            dispatchers = dispatchers,
            diagnostics = diagnostics,
            externalScope = CoroutineScope(context = SupervisorJob() + baseDispatcher),
        )
        return Harness(
            repository = repository,
            remote = remote,
            diagnostics = diagnostics,
            mainDispatcher = mainDispatcher,
        )
    }

    private fun validActivity(
        isFinishing: Boolean = false,
        isDestroyed: Boolean = false,
        isChangingConfigurations: Boolean = false,
    ): Activity = mockk(relaxed = true) {
        every { this@mockk.isFinishing } returns isFinishing
        every { this@mockk.isDestroyed } returns isDestroyed
        every { this@mockk.isChangingConfigurations } returns isChangingConfigurations
    }

    private fun mockInAppProduct(productId: String = "donation_low"): ProductDetails =
        mockk(relaxed = true) {
            every { this@mockk.productId } returns productId
            every { oneTimePurchaseOfferDetails } returns null
            every { oneTimePurchaseOfferDetailsList } returns emptyList()
        }

    private fun mockSubProduct(productId: String = "sub_monthly"): ProductDetails {
        val offer: ProductDetails.SubscriptionOfferDetails = mockk(relaxed = true) {
            every { offerToken } returns "sub-offer-token"
        }
        return mockk(relaxed = true) {
            every { this@mockk.productId } returns productId
            every { subscriptionOfferDetails } returns listOf(offer)
        }
    }

    private fun mockPurchase(
        token: String,
        products: List<String>,
        state: Int = Purchase.PurchaseState.PURCHASED,
        acknowledged: Boolean = false,
    ): Purchase = mockk(relaxed = true) {
        every { purchaseToken } returns token
        every { this@mockk.productsList } returns products.map { productId -> Purchase.Product(productId, 1) }
        every { purchaseState } returns state
        every { isAcknowledged } returns acknowledged
    }

    private fun okPurchases(purchases: List<Purchase>): BillingCallResult<List<Purchase>> =
        BillingCallResult(billingResult = billingResult(code = BillingClient.BillingResponseCode.OK), data = purchases)

    private fun billingResult(code: Int, debugMessage: String = ""): BillingResult =
        BillingResult.newBuilder()
            .setResponseCode(code)
            .setDebugMessage(debugMessage)
            .build()

    private class Harness(
        val repository: DefaultBillingRepository,
        val remote: FakeBillingRemoteDataSource,
        val diagnostics: RecordingDiagnosticsReporter,
        val mainDispatcher: TrackingDispatcher,
    )

    private data class LaunchedFlow(
        val productId: String,
        val offerToken: String?,
    )

    private class FakeBillingRemoteDataSource(
        var ready: Boolean = true,
    ) : BillingRemoteDataSource {

        private val _purchaseUpdates = MutableSharedFlow<BillingRemoteDataSource.PurchasesUpdate>(
            extraBufferCapacity = 32,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
        override val purchaseUpdates: Flow<BillingRemoteDataSource.PurchasesUpdate> =
            _purchaseUpdates.asSharedFlow()

        private val _connectionEvents = MutableSharedFlow<BillingRemoteDataSource.ConnectionEvent>(
            extraBufferCapacity = 32,
            onBufferOverflow = BufferOverflow.DROP_OLDEST,
        )
        override val connectionEvents: Flow<BillingRemoteDataSource.ConnectionEvent> =
            _connectionEvents.asSharedFlow()

        val productQueries: MutableList<Pair<List<String>, String>> = mutableListOf()
        val consumedTokens: MutableList<String> = mutableListOf()
        val acknowledgedTokens: MutableList<String> = mutableListOf()
        val launchedFlows: MutableList<LaunchedFlow> = mutableListOf()
        var startConnectionCount: Int = 0
        var closeCount: Int = 0

        var onEnsureConnected: suspend () -> BillingResult = {
            ready = true
            BillingResult.newBuilder().setResponseCode(BillingClient.BillingResponseCode.OK).build()
        }
        var onQueryProductDetails: suspend (List<String>, String) -> BillingCallResult<List<ProductDetails>> =
            { _, _ ->
                BillingCallResult(
                    billingResult = BillingResult.newBuilder()
                        .setResponseCode(BillingClient.BillingResponseCode.OK)
                        .build(),
                    data = emptyList(),
                )
            }
        var onQueryPurchases: suspend (String) -> BillingCallResult<List<Purchase>> = { _ ->
            BillingCallResult(
                billingResult = BillingResult.newBuilder()
                    .setResponseCode(BillingClient.BillingResponseCode.OK)
                    .build(),
                data = emptyList(),
            )
        }
        var onConsumePurchase: suspend (String) -> BillingCallResult<Unit> = {
            BillingCallResult(
                billingResult = BillingResult.newBuilder()
                    .setResponseCode(BillingClient.BillingResponseCode.OK)
                    .build(),
                data = Unit,
            )
        }
        var onAcknowledgePurchase: suspend (String) -> BillingCallResult<Unit> = {
            BillingCallResult(
                billingResult = BillingResult.newBuilder()
                    .setResponseCode(BillingClient.BillingResponseCode.OK)
                    .build(),
                data = Unit,
            )
        }
        var onLaunchBillingFlow: suspend (Activity, ProductDetails, String?) -> BillingResult =
            { _, _, _ ->
                BillingResult.newBuilder()
                    .setResponseCode(BillingClient.BillingResponseCode.OK)
                    .build()
            }

        override val isReady: Boolean
            get() = ready

        override fun startConnection() {
            startConnectionCount++
        }

        override suspend fun ensureConnected(maxAttempts: Int): BillingResult = onEnsureConnected()

        override suspend fun queryProductDetails(
            productIds: List<String>,
            productType: String,
            retryStrategy: BillingRetryStrategy,
        ): BillingCallResult<List<ProductDetails>> {
            productQueries += productIds to productType
            return onQueryProductDetails(productIds, productType)
        }

        override suspend fun queryPurchases(
            productType: String,
            retryStrategy: BillingRetryStrategy,
        ): BillingCallResult<List<Purchase>> = onQueryPurchases(productType)

        override suspend fun consumePurchase(
            purchaseToken: String,
            retryStrategy: BillingRetryStrategy,
        ): BillingCallResult<Unit> {
            consumedTokens += purchaseToken
            return onConsumePurchase(purchaseToken)
        }

        override suspend fun acknowledgePurchase(
            purchaseToken: String,
            retryStrategy: BillingRetryStrategy,
        ): BillingCallResult<Unit> {
            acknowledgedTokens += purchaseToken
            return onAcknowledgePurchase(purchaseToken)
        }

        override suspend fun launchBillingFlow(
            activity: Activity,
            details: ProductDetails,
            offerToken: String?,
        ): BillingResult {
            launchedFlows += LaunchedFlow(productId = details.productId, offerToken = offerToken)
            return onLaunchBillingFlow(activity, details, offerToken)
        }

        override fun close() {
            closeCount++
            ready = false
        }

        fun emitConnectionEvent(event: BillingRemoteDataSource.ConnectionEvent) {
            _connectionEvents.tryEmit(value = event)
        }

        fun emitPurchaseUpdate(billingResult: BillingResult, purchases: List<Purchase>?) {
            _purchaseUpdates.tryEmit(
                value = BillingRemoteDataSource.PurchasesUpdate(
                    billingResult = billingResult,
                    purchases = purchases,
                ),
            )
        }
    }

    private class TrackingDispatcher(
        private val delegate: CoroutineDispatcher,
    ) : CoroutineDispatcher() {
        private val active = ThreadLocal.withInitial { false }

        val isExecuting: Boolean
            get() = active.get() == true

        override fun dispatch(context: CoroutineContext, block: Runnable) {
            delegate.dispatch(
                context = context,
                block = {
                    val previous = active.get() == true
                    active.set(true)
                    try {
                        block.run()
                    } finally {
                        active.set(previous)
                    }
                },
            )
        }
    }

    private class RecordingDiagnosticsReporter : DiagnosticsReporter {
        val breadcrumbs: MutableList<Pair<String, Map<String, String>>> = mutableListOf()
        val nonFatals: MutableList<Throwable> = mutableListOf()

        override fun logBreadcrumb(message: String, attributes: Map<String, String>) {
            breadcrumbs += message to attributes
        }

        override fun reportViewModelError(
            viewModelName: String,
            action: String,
            throwable: Throwable,
            extraKeys: Map<String, String>,
        ) = Unit

        override fun recordNonFatal(throwable: Throwable, attributes: Map<String, String>) {
            nonFatals += throwable
        }
    }
}
