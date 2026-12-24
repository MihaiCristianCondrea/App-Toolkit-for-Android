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
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailableAt
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.constants.BillingRetryConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.mappers.isRetryable
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.mappers.toFailureResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.BillingCallResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.BillingRetryStrategy
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.PurchaseEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.PurchaseResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.remote.BillingRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.transformers.primaryOneTimePurchaseOffer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration.Companion.milliseconds

/**
 * Coordinates purchase launches, settlement decisions, purchase-token deduplication, and billing
 * event publication over [BillingRemoteDataSource].
 *
 * Purchase attribution: Play's cancel and failure callbacks name no product, so they are reported
 * for the launch in progress. A successful callback names its products, so it ends that launch
 * when one of its purchases is for the launched product, or when it carries no purchase at all; a
 * purchase of another product, such as one completed on another device, is settled and reported
 * on its own without ending it. Each
 * launch is a separate attempt, so the late cleanup of one attempt never ends a newer attempt, even
 * for the same product.
 *
 * Recovery: every (re)connection the remote data source reports as connected settles the purchases
 * Play holds for the app, so a purchase completed while billing was disconnected is consumed or
 * acknowledged once billing is back.
 *
 * Koin shares one [BillingRemoteDataSource] and repository per graph through the
 * [BillingRepository] binding.
 */
class DefaultBillingRepository internal constructor(
    private val remoteDataSource: BillingRemoteDataSource,
    private val dispatchers: DispatcherProvider,
    private val diagnostics: DiagnosticsReporter,
    externalScope: CoroutineScope,
) : BillingRepository {

    private val scope = CoroutineScope(
        context = externalScope.coroutineContext + SupervisorJob(parent = externalScope.coroutineContext[Job]),
    )
    private val closed = AtomicBoolean(false)

    private val _productDetails = MutableSharedFlow<Map<String, ProductDetails>>(replay = 1)
    override val productDetails: Flow<Map<String, ProductDetails>> =
        _productDetails.asSharedFlow()

    private val _purchaseResult = MutableSharedFlow<PurchaseEvent>(
        extraBufferCapacity = BillingRetryConstants.PURCHASE_RESULT_BUFFER_CAPACITY,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val purchaseEvents: Flow<PurchaseEvent> = _purchaseResult.asSharedFlow()
    override val purchaseResult: Flow<PurchaseResult> = purchaseEvents.map { it.result }

    /**
     * The purchase launch in flight or whose Play sheet is open.
     *
     * Play's failure and cancel callbacks carry no product identity, so they are attributed to
     * this launch's product and end it. A successful callback ends it when its purchases include
     * that product or when it carries none. A failed launch ends only its own attempt: attempts are compared by
     * identity, so a delayed cleanup cannot end a newer attempt for the same product. Concurrent
     * launches are rejected rather than overwriting it.
     */
    private val activeLaunch = AtomicReference<LaunchAttempt?>(null)

    /**
     * One purchase launch for [productId]. A class, not a data class: two launches of the same
     * product are different attempts, told apart by reference.
     */
    private class LaunchAttempt(val productId: String)

    /**
     * Purchase tokens whose consumption or acknowledgement is in flight or has succeeded.
     *
     * One purchase can reach [handlePurchases] from the purchase callback and from
     * [processPastPurchases] at the same time. Consuming a token twice fails the second call with
     * `ITEM_NOT_OWNED`, which would show a failure right after the success. A token leaves the set
     * only when settling it fails, so a later pass can retry it.
     */
    private val settlingTokens: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /**
     * Product type of every product launched here, keyed by product id. [Purchase] does not carry
     * its type, yet consuming a subscription fails, and Play refunds a subscription that is not
     * acknowledged within three days.
     */
    private val launchedProductTypes: MutableMap<String, String> = ConcurrentHashMap()

    init {
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            remoteDataSource.purchaseUpdates.collect { update ->
                handlePurchaseUpdate(
                    billingResult = update.billingResult,
                    purchases = update.purchases,
                )
            }
        }
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            remoteDataSource.connectionEvents.collect { event ->
                handleConnectionEvent(event = event)
            }
        }
        remoteDataSource.startConnection()
    }

    private fun handleConnectionEvent(event: BillingRemoteDataSource.ConnectionEvent) {
        when (event) {
            BillingRemoteDataSource.ConnectionEvent.Connected ->
                scope.launch { processPastPurchases() }

            is BillingRemoteDataSource.ConnectionEvent.Failed ->
                emitPurchaseResult(result = event.billingResult.toFailureResult())
        }
    }

    /**
     * Handles one `PurchasesUpdatedListener` callback. A successful one ends the active launch when
     * it carries a purchase of the launched product or no purchase at all, and settles every
     * purchase it carries.
     * Any other one ends the active launch and is reported for its product.
     *
     * An empty successful callback names no purchase at all, so it can only answer the open sheet:
     * it ends the launch rather than leaving it in progress for good.
     */
    private fun handlePurchaseUpdate(
        billingResult: BillingResult,
        purchases: List<Purchase>?,
    ) {
        if ((billingResult.responseCode == BillingClient.BillingResponseCode.OK) && (purchases != null)) {
            activeLaunch.get()?.let { attempt ->
                if (purchases.isEmpty() || purchases.any { purchase -> attempt.productId in purchase.productIds }) {
                    activeLaunch.compareAndSet(attempt, null)
                }
            }
            handlePurchases(purchases = purchases)
            return
        }

        val productId: String? = activeLaunch.getAndSet(null)?.productId
        val productIds: List<String> = listOfNotNull(productId)
        scope.launch {
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.USER_CANCELED ->
                    emitPurchaseResult(result = PurchaseResult.UserCancelled, productIds = productIds)

                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED,
                BillingClient.BillingResponseCode.ITEM_NOT_OWNED,
                -> {
                    if (!processPastPurchasesAndReportHandled(expectedProductId = productId)) {
                        emitPurchaseResult(result = billingResult.toFailureResult(), productIds = productIds)
                    }
                }

                else -> {
                    if (billingResult.isRetryable()) {
                        retryPurchaseUpdate(
                            billingResult = billingResult,
                            purchases = purchases,
                            productId = productId,
                        )
                    } else {
                        emitPurchaseResult(result = billingResult.toFailureResult(), productIds = productIds)
                    }
                }
            }
        }
    }

    /**
     * Reports pending purchases and settles completed ones. A typed query resolves purchases whose
     * type is unknown.
     *
     * @param productType Type supplied by the purchase query, if available.
     * @param expectedProductId Limits the result to a specific product when supplied.
     * @return Whether a matching purchase was pending or needed settlement.
     */
    private fun handlePurchases(
        purchases: List<Purchase>,
        productType: String? = null,
        expectedProductId: String? = null,
    ): Boolean {
        var handledAny = false
        var hasUnknownType = false
        purchases.forEach { purchase ->
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    if (!purchase.isAcknowledged) {
                        handledAny = handledAny || expectedProductId == null || expectedProductId in purchase.productIds
                        when (productType ?: purchase.launchedProductType()) {
                            BillingClient.ProductType.SUBS -> settlePurchase(
                                purchase = purchase,
                                settle = { remoteDataSource.acknowledgePurchase(purchaseToken = purchase.purchaseToken) },
                            )

                            BillingClient.ProductType.INAPP -> settlePurchase(
                                purchase = purchase,
                                settle = { remoteDataSource.consumePurchase(purchaseToken = purchase.purchaseToken) },
                            )

                            else -> hasUnknownType = true
                        }
                    }
                }

                Purchase.PurchaseState.PENDING -> {
                    handledAny = handledAny || expectedProductId == null || expectedProductId in purchase.productIds
                    emitPurchaseResult(result = PurchaseResult.Pending, productIds = purchase.productIds)
                }

                else -> Unit
            }
        }
        if (hasUnknownType) {
            scope.launch { processPastPurchases() }
        }
        return handledAny
    }

    private val Purchase.productIds: List<String>
        get() = productsList.map { product -> product.productId }

    private fun Purchase.launchedProductType(): String? =
        productIds.firstNotNullOfOrNull { productId -> launchedProductTypes[productId] }

    /** Claims the purchase token before settlement and releases the claim on failure for later recovery. */
    private fun settlePurchase(
        purchase: Purchase,
        settle: suspend () -> BillingCallResult<Unit>,
    ) {
        val purchaseToken: String = purchase.purchaseToken
        if (!settlingTokens.add(purchaseToken)) return

        scope.launch {
            val (billingResult) = try {
                settle()
            } catch (throwable: Throwable) {
                settlingTokens.remove(purchaseToken)
                throw throwable
            }
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                settlingTokens.remove(purchaseToken)
            }
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK ->
                    emitPurchaseResult(result = PurchaseResult.Success, productIds = purchase.productIds)

                else -> emitPurchaseResult(result = billingResult.toFailureResult(), productIds = purchase.productIds)
            }
        }
    }

    /** Play Billing answers through its own callbacks, so the queries need no dispatcher switch. */
    override suspend fun processPastPurchases() {
        processPastPurchasesAndReportHandled()
    }

    private suspend fun processPastPurchasesAndReportHandled(expectedProductId: String? = null): Boolean {
        val handledInApp: Boolean = processPastPurchases(
            productType = BillingClient.ProductType.INAPP,
            expectedProductId = expectedProductId,
        )
        val handledSubs: Boolean = processPastPurchases(
            productType = BillingClient.ProductType.SUBS,
            expectedProductId = expectedProductId,
        )
        return handledInApp || handledSubs
    }

    /**
     * A device without subscription support has no subscriptions to recover, so this is not a
     * failure to show the user.
     */
    private suspend fun processPastPurchases(productType: String, expectedProductId: String?): Boolean {
        val (billingResult, purchasesList) = remoteDataSource.queryPurchases(
            productType = productType,
            retryStrategy = BillingRetryStrategy.Exponential(),
        )
        val responseCode: Int = billingResult.responseCode
        return when {
            responseCode == BillingClient.BillingResponseCode.OK ->
                purchasesList?.let { purchases ->
                    handlePurchases(
                        purchases = purchases,
                        productType = productType,
                        expectedProductId = expectedProductId,
                    )
                } ?: false

            (productType == BillingClient.ProductType.SUBS) &&
                (responseCode == BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED) -> false

            !billingResult.isRetryable() -> {
                diagnostics.logBreadcrumb(
                    message = "Past purchases query failed",
                    attributes = mapOf(
                        "productType" to productType,
                        "responseCode" to responseCode.toString(),
                    ),
                )
                emitPurchaseResult(result = billingResult.toFailureResult())
                false
            }

            else -> false
        }
    }

    /**
     * Queries product details for [productIds], resolving one-time products first and querying
     * subscriptions only for any IDs not returned by the one-time query.
     */
    override suspend fun queryProductDetails(productIds: List<String>) {
        val normalizedIds: List<String> = productIds.filter(String::isNotBlank).distinct()
        if (normalizedIds.isEmpty()) {
            _productDetails.emit(value = emptyMap())
            return
        }

        val inAppResult: BillingCallResult<List<ProductDetails>> = remoteDataSource.queryProductDetails(
            productIds = normalizedIds,
            productType = BillingClient.ProductType.INAPP,
            retryStrategy = BillingRetryStrategy.Simple(),
        )
        if (inAppResult.billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            emitPurchaseResult(result = inAppResult.billingResult.toFailureResult())
            return
        }

        val resolvedProducts: MutableMap<String, ProductDetails> =
            inAppResult.data.orEmpty().associateByTo(linkedMapOf()) { it.productId }

        val unresolvedIds: List<String> = normalizedIds.filterNot(resolvedProducts::containsKey)
        if (unresolvedIds.isNotEmpty()) {
            val subsResult: BillingCallResult<List<ProductDetails>> = remoteDataSource.queryProductDetails(
                productIds = unresolvedIds,
                productType = BillingClient.ProductType.SUBS,
                retryStrategy = BillingRetryStrategy.Simple(),
            )
            when (subsResult.billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    subsResult.data.orEmpty().forEach { details ->
                        resolvedProducts[details.productId] = details
                    }
                }

                BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED -> Unit

                else -> {
                    if (resolvedProducts.isEmpty()) {
                        emitPurchaseResult(result = subsResult.billingResult.toFailureResult())
                        return
                    }
                    diagnostics.logBreadcrumb(
                        message = "Subscription product details query failed",
                        attributes = mapOf(
                            "responseCode" to subsResult.billingResult.responseCode.toString(),
                        ),
                    )
                }
            }
        }

        _productDetails.emit(value = resolvedProducts)
    }

    override fun launchInAppDonationFlow(
        activity: Activity,
        details: ProductDetails,
    ) {
        launchBillingFlow(
            activity = activity,
            details = details,
            productType = BillingClient.ProductType.INAPP,
            offerToken = details.primaryOfferToken(productType = BillingClient.ProductType.INAPP),
        )
    }

    override fun launchSubscriptionFlow(
        activity: Activity,
        details: ProductDetails,
        offerToken: String?,
    ) {
        launchBillingFlow(
            activity = activity,
            details = details,
            productType = BillingClient.ProductType.SUBS,
            offerToken = offerToken?.takeIf { it.isNotBlank() }
                ?: details.primaryOfferToken(productType = BillingClient.ProductType.SUBS),
        )
    }

    /**
     * A failed launch ends only its own attempt: a callback may already have ended it and a newer
     * launch, even of the same product, may have started since.
     */
    private fun launchBillingFlow(
        activity: Activity,
        details: ProductDetails,
        productType: String,
        offerToken: String?,
    ) {
        if (closed.get() || !scope.isActive) {
            emitPurchaseResult(
                result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                productIds = listOf(details.productId),
            )
            return
        }

        if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
            logInvalidActivity(activity = activity, details = details, productType = productType)
            emitPurchaseResult(
                result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                productIds = listOf(details.productId),
            )
            return
        }

        if ((productType == BillingClient.ProductType.SUBS) && offerToken.isNullOrBlank()) {
            diagnostics.logBreadcrumb(
                message = "Billing flow skipped: missing subscription offer token",
                attributes = mapOf("productId" to details.productId),
            )
            emitPurchaseResult(
                result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                productIds = listOf(details.productId),
            )
            return
        }

        val attempt = LaunchAttempt(productId = details.productId)
        if (!activeLaunch.compareAndSet(null, attempt)) {
            val activeProductId: String = activeLaunch.get()?.productId.orEmpty()
            diagnostics.logBreadcrumb(
                message = "Billing flow skipped: launch already in progress",
                attributes = mapOf(
                    "productId" to details.productId,
                    "activeProductId" to activeProductId,
                ),
            )
            if (activeProductId != details.productId) {
                emitPurchaseResult(
                    result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                    productIds = listOf(details.productId),
                )
            }
            return
        }

        val activityRef = WeakReference(activity)
        scope.launch(context = dispatchers.main) {
            var handedOffToPlay = false
            try {
                if (!remoteDataSource.isReady) {
                    val connectResult: BillingResult = remoteDataSource.ensureConnected()
                    if (connectResult.responseCode != BillingClient.BillingResponseCode.OK) {
                        emitPurchaseResult(
                            result = connectResult.toFailureResult(),
                            productIds = listOf(details.productId),
                        )
                        return@launch
                    }
                }

                val hostActivity: Activity? = activityRef.get()
                if (hostActivity == null) {
                    diagnostics.logBreadcrumb(
                        message = "Billing flow skipped after reconnect: activity cleared",
                        attributes = mapOf("productId" to details.productId),
                    )
                    emitPurchaseResult(
                        result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                        productIds = listOf(details.productId),
                    )
                    return@launch
                }

                if (!hostActivity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
                    logInvalidActivity(
                        activity = hostActivity,
                        details = details,
                        productType = productType,
                    )
                    emitPurchaseResult(
                        result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                        productIds = listOf(details.productId),
                    )
                    return@launch
                }

                if (!remoteDataSource.isReady) {
                    emitPurchaseResult(
                        result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                        productIds = listOf(details.productId),
                    )
                    return@launch
                }

                launchedProductTypes[details.productId] = productType
                diagnostics.logBreadcrumb(
                    message = "Billing flow launch",
                    attributes = mapOf(
                        "productId" to details.productId,
                        "productType" to productType,
                        "billingReady" to remoteDataSource.isReady.toString(),
                        "activity" to hostActivity::class.java.simpleName,
                        "isFinishing" to hostActivity.isFinishing.toString(),
                        "isDestroyed" to hostActivity.isDestroyed.toString(),
                        "offerTokenProvided" to (!offerToken.isNullOrBlank()).toString(),
                        "offerTokenLength" to (offerToken?.length?.toString() ?: "0"),
                    ),
                )

                val billingResult: BillingResult = try {
                    remoteDataSource.launchBillingFlow(
                        activity = hostActivity,
                        details = details,
                        offerToken = offerToken,
                    )
                } catch (error: CancellationException) {
                    throw error
                } catch (throwable: Throwable) {
                    diagnostics.recordNonFatal(
                        throwable = throwable,
                        attributes = mapOf(
                            "operation" to "launchBillingFlow",
                            "product_id" to details.productId,
                            "product_type" to productType,
                        ),
                    )
                    emitPurchaseResult(
                        result = PurchaseResult.Failed(reason = PurchaseResult.Failed.Reason.LAUNCH_UNAVAILABLE),
                        productIds = listOf(details.productId),
                    )
                    return@launch
                }

                diagnostics.logBreadcrumb(
                    message = "Billing flow result",
                    attributes = mapOf(
                        "responseCode" to billingResult.responseCode.toString(),
                        "debugMessage" to billingResult.debugMessage,
                    ),
                )

                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    handedOffToPlay = true
                } else {
                    val result: PurchaseResult = when (billingResult.responseCode) {
                        BillingClient.BillingResponseCode.USER_CANCELED -> PurchaseResult.UserCancelled
                        else -> billingResult.toFailureResult()
                    }
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                        activeLaunch.compareAndSet(attempt, null)
                        if (!processPastPurchasesAndReportHandled(expectedProductId = details.productId)) {
                            emitPurchaseResult(result = result, productIds = listOf(details.productId))
                        }
                    } else {
                        emitPurchaseResult(result = result, productIds = listOf(details.productId))
                    }
                }
            } finally {
                if (!handedOffToPlay) {
                    activeLaunch.compareAndSet(attempt, null)
                }
            }
        }
    }

    /** Cancels in-flight work and closes the remote billing data source. Called by Koin on close. */
    internal fun close() {
        if (!closed.compareAndSet(false, true)) return
        activeLaunch.set(null)
        scope.cancel()
        remoteDataSource.close()
    }

    private fun logInvalidActivity(
        activity: Activity,
        details: ProductDetails,
        productType: String,
    ) {
        diagnostics.logBreadcrumb(
            message = "Billing flow skipped: invalid activity",
            attributes = mapOf(
                "productId" to details.productId,
                "productType" to productType,
                "isFinishing" to activity.isFinishing.toString(),
                "isDestroyed" to activity.isDestroyed.toString(),
                "isChangingConfigurations" to activity.isChangingConfigurations.toString(),
            ),
        )
    }

    private fun emitPurchaseResult(result: PurchaseResult, productIds: List<String> = emptyList()) {
        _purchaseResult.tryEmit(value = PurchaseEvent(result = result, productIds = productIds))
    }

    private suspend fun retryPurchaseUpdate(
        billingResult: BillingResult,
        purchases: List<Purchase>?,
        productId: String?,
    ) {
        delay(duration = BillingRetryConstants.RETRY_DELAY_SIMPLE_MS.milliseconds)
        if (purchases.isNullOrEmpty()) {
            val handledAny: Boolean = processPastPurchasesAndReportHandled(expectedProductId = productId)
            if (!handledAny) {
                emitPurchaseResult(
                    result = billingResult.toFailureResult(),
                    productIds = listOfNotNull(productId),
                )
            }
        } else {
            handlePurchases(purchases = purchases)
        }
    }

    /** Returns the default offer token for the product type when one is available. */
    private fun ProductDetails.primaryOfferToken(productType: String): String? =
        when (productType) {
            BillingClient.ProductType.SUBS ->
                subscriptionOfferDetails?.firstOrNull()?.offerToken?.takeIf { it.isNotBlank() }

            else ->
                primaryOneTimePurchaseOffer()?.offerToken?.takeIf { it.isNotBlank() }
        }
}
