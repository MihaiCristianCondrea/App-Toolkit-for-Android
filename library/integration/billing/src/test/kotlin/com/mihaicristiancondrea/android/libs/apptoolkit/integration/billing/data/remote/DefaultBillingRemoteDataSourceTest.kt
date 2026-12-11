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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.remote

import android.app.Activity
import android.content.Context
import android.text.TextUtils
import com.android.billingclient.api.AcknowledgePurchaseResponseListener
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeResponseListener
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.ProductDetailsResponseListener
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesResponseListener
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsResult
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.BillingRetryStrategy
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.coroutines.CoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultBillingRemoteDataSourceTest {

    @BeforeEach
    fun stubTextUtils() {
        mockkStatic(TextUtils::class)
        every { TextUtils.isEmpty(any()) } answers { firstArg<CharSequence?>().isNullOrEmpty() }
    }

    @AfterEach
    fun unstubTextUtils() {
        unmockkStatic(TextUtils::class)
    }

    @Test
    fun `duplicate timeout callback on queryPurchases preserves first result`() = runTest {
        val harness = createHarness()
        val purchase: Purchase = mockk(relaxed = true)
        every { harness.client.queryPurchasesAsync(any(), any()) } answers {
            val listener = secondArg<PurchasesResponseListener>()
            listener.onQueryPurchasesResponse(
                billingResult(code = BillingClient.BillingResponseCode.OK),
                listOf(purchase),
            )
            listener.onQueryPurchasesResponse(
                billingResult(
                    code = BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
                    debugMessage = "Timeout communicating with service",
                ),
                emptyList(),
            )
        }
        try {
            val result = harness.dataSource.queryPurchases(
                productType = BillingClient.ProductType.INAPP,
            )

            assertEquals(BillingClient.BillingResponseCode.OK, result.billingResult.responseCode)
            assertEquals(listOf(purchase), result.data)
        } finally {
            harness.dataSource.close()
        }
    }

    @Test
    fun `concurrent SDK callbacks complete without double resume`() = runTest {
        val harness = createHarness()
        lateinit var capturedListener: PurchasesResponseListener
        every { harness.client.queryPurchasesAsync(any(), any()) } answers {
            capturedListener = secondArg()
        }
        val deferred = async(start = CoroutineStart.UNDISPATCHED) {
            harness.dataSource.queryPurchases(
                productType = BillingClient.ProductType.INAPP,
                retryStrategy = BillingRetryStrategy.Simple(maxAttempts = 1),
            )
        }
        val pool = Executors.newFixedThreadPool(2)
        val start = CountDownLatch(1)
        try {
            val firstPurchase: Purchase = mockk(relaxed = true)
            val secondPurchase: Purchase = mockk(relaxed = true)
            val tasks = listOf(firstPurchase, secondPurchase).map { purchase ->
                pool.submit {
                    check(start.await(5, TimeUnit.SECONDS))
                    capturedListener.onQueryPurchasesResponse(
                        billingResult(code = BillingClient.BillingResponseCode.OK),
                        listOf(purchase),
                    )
                }
            }
            start.countDown()
            tasks.forEach { it.get(5, TimeUnit.SECONDS) }

            val result = deferred.await()
            assertEquals(BillingClient.BillingResponseCode.OK, result.billingResult.responseCode)
            assertEquals(1, result.data?.size)
        } finally {
            pool.shutdownNow()
            harness.dataSource.close()
        }
    }

    @Test
    fun `SDK callbacks arriving after cancellation are ignored`() = runTest {
        val harness = createHarness()
        lateinit var capturedListener: PurchasesResponseListener
        every { harness.client.queryPurchasesAsync(any(), any()) } answers {
            capturedListener = secondArg()
        }
        val deferred = async(start = CoroutineStart.UNDISPATCHED) {
            harness.dataSource.queryPurchases(productType = BillingClient.ProductType.INAPP)
        }
        try {
            deferred.cancel()
            capturedListener.onQueryPurchasesResponse(
                billingResult(code = BillingClient.BillingResponseCode.OK),
                emptyList(),
            )
            capturedListener.onQueryPurchasesResponse(
                billingResult(code = BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE),
                emptyList(),
            )
            deferred.join()

            assertTrue(deferred.isCancelled)
        } finally {
            harness.dataSource.close()
        }
    }

    @Test
    fun `late callback from previous retry attempt cannot complete next attempt`() = runTest {
        val harness = createHarness()
        val listeners = mutableListOf<PurchasesResponseListener>()
        every { harness.client.queryPurchasesAsync(any(), any()) } answers {
            listeners += secondArg<PurchasesResponseListener>()
        }
        val deferred = async {
            harness.dataSource.queryPurchases(
                productType = BillingClient.ProductType.INAPP,
                retryStrategy = BillingRetryStrategy.Simple(maxAttempts = 2, delayMillis = 100L),
            )
        }
        try {
            advanceUntilIdle()
            assertEquals(1, listeners.size)
            listeners[0].onQueryPurchasesResponse(
                billingResult(code = BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE),
                emptyList(),
            )
            advanceUntilIdle()
            assertEquals(2, listeners.size)

            val stalePurchase: Purchase = mockk(relaxed = true)
            val retryPurchase: Purchase = mockk(relaxed = true)
            listeners[0].onQueryPurchasesResponse(
                billingResult(code = BillingClient.BillingResponseCode.OK),
                listOf(stalePurchase),
            )
            assertFalse(deferred.isCompleted)

            listeners[1].onQueryPurchasesResponse(
                billingResult(code = BillingClient.BillingResponseCode.OK),
                listOf(retryPurchase),
            )
            val result = deferred.await()
            assertEquals(BillingClient.BillingResponseCode.OK, result.billingResult.responseCode)
            assertEquals(listOf(retryPurchase), result.data)
        } finally {
            harness.dataSource.close()
        }
    }

    @Test
    fun `concurrent ensureConnected requests share one startConnection attempt`() = runTest {
        val harness = createHarness(isReady = false)
        val stateListeners = mutableListOf<BillingClientStateListener>()
        every { harness.client.startConnection(any()) } answers {
            stateListeners += firstArg<BillingClientStateListener>()
        }
        try {
            val first = async { harness.dataSource.ensureConnected() }
            val second = async { harness.dataSource.ensureConnected() }
            advanceUntilIdle()

            assertEquals(1, stateListeners.size)
            verify(exactly = 1) { harness.client.startConnection(any()) }

            every { harness.client.isReady } returns true
            stateListeners.single().onBillingSetupFinished(
                billingResult(code = BillingClient.BillingResponseCode.OK),
            )
            advanceUntilIdle()

            assertEquals(BillingClient.BillingResponseCode.OK, first.await().responseCode)
            assertEquals(BillingClient.BillingResponseCode.OK, second.await().responseCode)
        } finally {
            harness.dataSource.close()
        }
    }

    @Test
    fun `ensureConnected joins an in-flight startConnection without starting a second connection`() =
        runTest {
            val harness = createHarness(isReady = false)
            val stateListeners = mutableListOf<BillingClientStateListener>()
            every { harness.client.startConnection(any()) } answers {
                stateListeners += firstArg<BillingClientStateListener>()
            }
            val events = mutableListOf<BillingRemoteDataSource.ConnectionEvent>()
            val collector = launch { harness.dataSource.connectionEvents.collect(events::add) }
            advanceUntilIdle()
            try {
                harness.dataSource.startConnection()
                val waiting = async { harness.dataSource.ensureConnected() }
                advanceUntilIdle()

                verify(exactly = 1) { harness.client.startConnection(any()) }

                every { harness.client.isReady } returns true
                stateListeners.single().onBillingSetupFinished(
                    billingResult(code = BillingClient.BillingResponseCode.OK),
                )
                advanceUntilIdle()

                assertEquals(BillingClient.BillingResponseCode.OK, waiting.await().responseCode)
                assertEquals(
                    listOf<BillingRemoteDataSource.ConnectionEvent>(
                        BillingRemoteDataSource.ConnectionEvent.Connected,
                    ),
                    events,
                )
            } finally {
                collector.cancel()
                harness.dataSource.close()
            }
        }

    @Test
    fun `disconnect after setup schedules synchronized reconnect and reports terminal failure`() =
        runTest {
            val harness = createHarness(isReady = false)
            val stateListeners = mutableListOf<BillingClientStateListener>()
            every { harness.client.startConnection(any()) } answers {
                stateListeners += firstArg<BillingClientStateListener>()
            }
            val events = mutableListOf<BillingRemoteDataSource.ConnectionEvent>()
            val collector = launch { harness.dataSource.connectionEvents.collect(events::add) }
            advanceUntilIdle()
            try {
                harness.dataSource.startConnection()
                every { harness.client.isReady } returns true
                stateListeners[0].onBillingSetupFinished(
                    billingResult(code = BillingClient.BillingResponseCode.OK),
                )
                advanceUntilIdle()
                assertEquals(
                    listOf<BillingRemoteDataSource.ConnectionEvent>(
                        BillingRemoteDataSource.ConnectionEvent.Connected,
                    ),
                    events,
                )

                every { harness.client.isReady } returns false
                stateListeners[0].onBillingServiceDisconnected()
                advanceUntilIdle()
                assertEquals(2, stateListeners.size)

                val terminalFailure = billingResult(
                    code = BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
                    debugMessage = "Play Store unavailable",
                )
                stateListeners[1].onBillingSetupFinished(terminalFailure)
                advanceUntilIdle()

                val failed = events.last() as BillingRemoteDataSource.ConnectionEvent.Failed
                assertEquals(BillingClient.BillingResponseCode.BILLING_UNAVAILABLE, failed.billingResult.responseCode)
            } finally {
                collector.cancel()
                harness.dataSource.close()
            }
        }

    @Test
    fun `every reconnection is reported once, whichever caller made it`() = runTest {
        val harness = createHarness(isReady = false)
        val stateListeners = mutableListOf<BillingClientStateListener>()
        every { harness.client.startConnection(any()) } answers {
            stateListeners += firstArg<BillingClientStateListener>()
        }
        val events = mutableListOf<BillingRemoteDataSource.ConnectionEvent>()
        val collector = launch { harness.dataSource.connectionEvents.collect(events::add) }
        advanceUntilIdle()
        try {
            // The first connection fails for good: nothing to report.
            harness.dataSource.startConnection()
            stateListeners[0].onBillingSetupFinished(
                billingResult(code = BillingClient.BillingResponseCode.BILLING_UNAVAILABLE),
            )
            advanceUntilIdle()
            assertEquals(emptyList<BillingRemoteDataSource.ConnectionEvent>(), events)

            // A launch reconnects on demand: reported, so past purchases are recovered.
            val onDemand = async { harness.dataSource.ensureConnected() }
            advanceUntilIdle()
            every { harness.client.isReady } returns true
            stateListeners[1].onBillingSetupFinished(billingResult(code = BillingClient.BillingResponseCode.OK))
            advanceUntilIdle()
            assertEquals(BillingClient.BillingResponseCode.OK, onDemand.await().responseCode)
            assertEquals(listOf<BillingRemoteDataSource.ConnectionEvent>(BillingRemoteDataSource.ConnectionEvent.Connected), events)

            // Asking again while connected is not a new connection.
            harness.dataSource.ensureConnected()
            advanceUntilIdle()
            assertEquals(1, events.size)

            // After a disconnect the client reconnected on its own: still reported once.
            stateListeners[1].onBillingServiceDisconnected()
            advanceUntilIdle()
            assertEquals(2, stateListeners.size)
            assertEquals(
                listOf<BillingRemoteDataSource.ConnectionEvent>(
                    BillingRemoteDataSource.ConnectionEvent.Connected,
                    BillingRemoteDataSource.ConnectionEvent.Connected,
                ),
                events,
            )
        } finally {
            collector.cancel()
            harness.dataSource.close()
        }
    }

    @Test
    fun `queryProductDetails, consumePurchase, and acknowledgePurchase retry transient failures`() =
        runTest {
            val harness = createHarness()
            val product: ProductDetails = mockk(relaxed = true) {
                every { productId } returns "donation_low"
            }
            val queryResult: QueryProductDetailsResult = mockk {
                every { productDetailsList } returns listOf(product)
            }
            var productAttempts = 0
            every { harness.client.queryProductDetailsAsync(any(), any()) } answers {
                val listener = secondArg<ProductDetailsResponseListener>()
                if (productAttempts++ == 0) {
                    listener.onProductDetailsResponse(
                        billingResult(code = BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE),
                        mockk(relaxed = true),
                    )
                } else {
                    listener.onProductDetailsResponse(
                        billingResult(code = BillingClient.BillingResponseCode.OK),
                        queryResult,
                    )
                }
            }
            var consumeAttempts = 0
            every { harness.client.consumeAsync(any(), any()) } answers {
                val listener = secondArg<ConsumeResponseListener>()
                if (consumeAttempts++ == 0) {
                    listener.onConsumeResponse(
                        billingResult(code = BillingClient.BillingResponseCode.NETWORK_ERROR),
                        "token-1",
                    )
                } else {
                    listener.onConsumeResponse(
                        billingResult(code = BillingClient.BillingResponseCode.OK),
                        "token-1",
                    )
                }
            }
            var acknowledgeAttempts = 0
            every { harness.client.acknowledgePurchase(any(), any()) } answers {
                val listener = secondArg<AcknowledgePurchaseResponseListener>()
                if (acknowledgeAttempts++ == 0) {
                    listener.onAcknowledgePurchaseResponse(
                        billingResult(code = BillingClient.BillingResponseCode.SERVICE_DISCONNECTED),
                    )
                } else {
                    listener.onAcknowledgePurchaseResponse(
                        billingResult(code = BillingClient.BillingResponseCode.OK),
                    )
                }
            }
            try {
                val detailsResult = harness.dataSource.queryProductDetails(
                    productIds = listOf("donation_low"),
                    productType = BillingClient.ProductType.INAPP,
                )
                val consumeResult = harness.dataSource.consumePurchase(purchaseToken = "token-1")
                val ackResult = harness.dataSource.acknowledgePurchase(purchaseToken = "token-2")

                assertEquals(2, productAttempts)
                assertEquals(listOf(product), detailsResult.data)
                assertEquals(2, consumeAttempts)
                assertEquals(BillingClient.BillingResponseCode.OK, consumeResult.billingResult.responseCode)
                assertEquals(2, acknowledgeAttempts)
                assertEquals(BillingClient.BillingResponseCode.OK, ackResult.billingResult.responseCode)
            } finally {
                harness.dataSource.close()
            }
        }

    @Test
    fun `launchBillingFlow executes on dispatchers main even when called from io`() = runTest {
        val harness = createHarness(isReady = true)
        var launchedOnMain = false
        every { harness.client.launchBillingFlow(any(), any()) } answers {
            launchedOnMain = harness.mainDispatcher.isExecuting
            billingResult(code = BillingClient.BillingResponseCode.OK)
        }
        val activity: Activity = mockk(relaxed = true)
        val details: ProductDetails = mockk(relaxed = true) {
            every { productId } returns "donation_low"
        }
        try {
            val result = withContext(context = harness.dispatchers.io) {
                harness.dataSource.launchBillingFlow(
                    activity = activity,
                    details = details,
                    offerToken = "offer-1",
                )
            }

            assertTrue(launchedOnMain)
            assertEquals(BillingClient.BillingResponseCode.OK, result.responseCode)
        } finally {
            harness.dataSource.close()
        }
    }

    @Test
    fun `close is idempotent, ignores late purchase updates, and prevents further connections`() =
        runTest {
            val harness = createHarness(isReady = true)
            val updates = mutableListOf<BillingRemoteDataSource.PurchasesUpdate>()
            val collector = launch { harness.dataSource.purchaseUpdates.collect(updates::add) }
            advanceUntilIdle()
            try {
                harness.dataSource.close()
                harness.dataSource.close()

                verify(exactly = 1) { harness.client.endConnection() }
                assertFalse(harness.dataSource.isReady)

                harness.listener.onPurchasesUpdated(
                    billingResult(code = BillingClient.BillingResponseCode.OK),
                    mutableListOf(),
                )
                val connectResult = harness.dataSource.ensureConnected()
                advanceUntilIdle()

                assertTrue(updates.isEmpty())
                assertEquals(BillingClient.BillingResponseCode.SERVICE_DISCONNECTED, connectResult.responseCode)
                verify(exactly = 0) { harness.client.startConnection(any()) }
            } finally {
                collector.cancel()
            }
        }

    private fun TestScope.createHarness(isReady: Boolean = true): Harness {
        val baseDispatcher = StandardTestDispatcher(scheduler = testScheduler)
        val mainDispatcher = TrackingDispatcher(delegate = baseDispatcher)
        val ioDispatcher = TrackingDispatcher(delegate = baseDispatcher)
        val dispatchers = object : DispatcherProvider {
            override val io: CoroutineDispatcher = ioDispatcher
            override val default: CoroutineDispatcher = baseDispatcher
            override val main: CoroutineDispatcher = mainDispatcher
            override val unconfined: CoroutineDispatcher = baseDispatcher
        }
        val client: BillingClient = mockk(relaxed = true) {
            every { this@mockk.isReady } returns isReady
            justRun { startConnection(any()) }
            justRun { endConnection() }
        }
        val context: Context = mockk(relaxed = true) {
            every { applicationContext } returns this
        }
        lateinit var capturedListener: PurchasesUpdatedListener
        val dataSource = DefaultBillingRemoteDataSource(
            context = context,
            dispatchers = dispatchers,
            diagnostics = mockk(relaxed = true),
            externalScope = CoroutineScope(context = SupervisorJob() + ioDispatcher),
            billingClientFactory = { _, listener ->
                capturedListener = listener
                client
            },
        )
        return Harness(
            dataSource = dataSource,
            client = client,
            listener = capturedListener,
            dispatchers = dispatchers,
            mainDispatcher = mainDispatcher,
        )
    }

    private fun billingResult(code: Int, debugMessage: String = ""): BillingResult =
        BillingResult.newBuilder()
            .setResponseCode(code)
            .setDebugMessage(debugMessage)
            .build()

    private class Harness(
        val dataSource: DefaultBillingRemoteDataSource,
        val client: BillingClient,
        val listener: PurchasesUpdatedListener,
        val dispatchers: DispatcherProvider,
        val mainDispatcher: TrackingDispatcher,
    )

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
}
