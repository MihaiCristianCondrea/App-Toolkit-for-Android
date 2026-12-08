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
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.constants.BillingRetryConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.mappers.isRetryable
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.BillingCallResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.BillingRetryStrategy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

/**
 * Default [BillingRemoteDataSource] backed by Google Play's [BillingClient].
 *
 * Centralizes initial connection, disconnect reconnection, and on-demand reconnection behind a
 * single synchronized in-flight connection attempt, guards every SDK callback against duplicate
 * resumes and cancellation, runs billing flow launches on [DispatcherProvider.main], and closes
 * the client at most once.
 *
 * Every connection is reported once as [BillingRemoteDataSource.ConnectionEvent.Connected],
 * however it came about: the first connection, a reconnection after a disconnect, an on-demand
 * [ensureConnected], or the client reconnecting on its own. A disconnect makes the next connection
 * reportable again.
 */
internal class DefaultBillingRemoteDataSource(
    context: Context,
    private val dispatchers: DispatcherProvider,
    private val diagnostics: DiagnosticsReporter,
    externalScope: CoroutineScope,
    billingClientFactory: (Context, PurchasesUpdatedListener) -> BillingClient = ::defaultBillingClient,
) : PurchasesUpdatedListener, BillingRemoteDataSource {

    private val scope = CoroutineScope(
        context = externalScope.coroutineContext + SupervisorJob(parent = externalScope.coroutineContext[Job]),
    )

    private val connectionMutex = Mutex()
    private val activeConnectionAttempt = AtomicReference<Deferred<BillingResult>?>(null)
    private val startupTriggered = AtomicBoolean(false)
    private val closed = AtomicBoolean(false)

    /** Whether the current connection has been reported; a disconnect clears it. */
    private val connectionReported = AtomicBoolean(false)

    private val _purchaseUpdates = MutableSharedFlow<BillingRemoteDataSource.PurchasesUpdate>(
        extraBufferCapacity = BillingRetryConstants.PURCHASE_RESULT_BUFFER_CAPACITY,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val purchaseUpdates: Flow<BillingRemoteDataSource.PurchasesUpdate> =
        _purchaseUpdates.asSharedFlow()

    private val _connectionEvents = MutableSharedFlow<BillingRemoteDataSource.ConnectionEvent>(
        extraBufferCapacity = BillingRetryConstants.PURCHASE_RESULT_BUFFER_CAPACITY,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val connectionEvents: Flow<BillingRemoteDataSource.ConnectionEvent> =
        _connectionEvents.asSharedFlow()

    private val billingClient: BillingClient = billingClientFactory(context, this)

    override val isReady: Boolean
        get() = !closed.get() && billingClient.isReady

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        if (closed.get()) return
        _purchaseUpdates.tryEmit(
            value = BillingRemoteDataSource.PurchasesUpdate(
                billingResult = billingResult,
                purchases = purchases?.toList(),
            ),
        )
    }

    override fun startConnection() {
        if (closed.get()) return
        if (!startupTriggered.compareAndSet(false, true)) return
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            connect(
                maxAttempts = BillingRetryConstants.DEFAULT_MAX_ATTEMPTS,
                force = true,
            )
        }
    }

    override suspend fun ensureConnected(maxAttempts: Int): BillingResult =
        connect(maxAttempts = maxAttempts, force = false)

    private suspend fun connect(
        maxAttempts: Int,
        force: Boolean,
    ): BillingResult {
        if (closed.get()) return serviceDisconnectedResult()
        if (!force && billingClient.isReady && (activeConnectionAttempt.get()?.isActive != true)) {
            reportConnected()
            return okResult()
        }

        val attempt: Deferred<BillingResult> = connectionMutex.withLock {
            if (closed.get()) return serviceDisconnectedResult()

            val existing: Deferred<BillingResult>? = activeConnectionAttempt.get()
            if (existing != null && existing.isActive) {
                existing
            } else if (!force && billingClient.isReady) {
                reportConnected()
                return okResult()
            } else {
                scope.async(start = CoroutineStart.UNDISPATCHED) {
                    runConnectionAttempts(maxAttempts = maxAttempts, forceInitial = force).also { result ->
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) reportConnected()
                    }
                }.also { created ->
                    activeConnectionAttempt.set(created)
                    created.invokeOnCompletion {
                        activeConnectionAttempt.compareAndSet(created, null)
                    }
                }
            }
        }

        return try {
            attempt.await()
        } catch (error: CancellationException) {
            if (closed.get() && currentCoroutineContext().isActive) {
                serviceDisconnectedResult()
            } else {
                throw error
            }
        }
    }

    override suspend fun queryProductDetails(
        productIds: List<String>,
        productType: String,
        retryStrategy: BillingRetryStrategy,
    ): BillingCallResult<List<ProductDetails>> {
        val products: List<QueryProductDetailsParams.Product> = productIds.map { productId ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(productType)
                .build()
        }
        val params: QueryProductDetailsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        return retryBillingCall(strategy = retryStrategy) {
            awaitBillingCallback { complete ->
                billingClient.queryProductDetailsAsync(params) { billingResult, result ->
                    complete(
                        BillingCallResult(
                            billingResult = billingResult,
                            data = result.productDetailsList,
                        ),
                    )
                }
            }
        }
    }

    override suspend fun queryPurchases(
        productType: String,
        retryStrategy: BillingRetryStrategy,
    ): BillingCallResult<List<Purchase>> {
        val params: QueryPurchasesParams = QueryPurchasesParams.newBuilder()
            .setProductType(productType)
            .build()

        return retryBillingCall(strategy = retryStrategy) {
            awaitBillingCallback { complete ->
                billingClient.queryPurchasesAsync(params) { billingResult, purchasesList ->
                    complete(
                        BillingCallResult(
                            billingResult = billingResult,
                            data = purchasesList,
                        ),
                    )
                }
            }
        }
    }

    override suspend fun consumePurchase(
        purchaseToken: String,
        retryStrategy: BillingRetryStrategy,
    ): BillingCallResult<Unit> {
        val params: ConsumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()

        return retryBillingCall(strategy = retryStrategy) {
            awaitBillingCallback { complete ->
                billingClient.consumeAsync(params) { billingResult, _ ->
                    complete(BillingCallResult(billingResult = billingResult, data = Unit))
                }
            }
        }
    }

    override suspend fun acknowledgePurchase(
        purchaseToken: String,
        retryStrategy: BillingRetryStrategy,
    ): BillingCallResult<Unit> {
        val params: AcknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()

        return retryBillingCall(strategy = retryStrategy) {
            awaitBillingCallback { complete ->
                billingClient.acknowledgePurchase(params) { billingResult ->
                    complete(BillingCallResult(billingResult = billingResult, data = Unit))
                }
            }
        }
    }

    override suspend fun launchBillingFlow(
        activity: Activity,
        details: ProductDetails,
        offerToken: String?,
    ): BillingResult = withContext(context = dispatchers.main) {
        val paramsBuilder: BillingFlowParams.ProductDetailsParams.Builder =
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
        if (!offerToken.isNullOrBlank()) {
            paramsBuilder.setOfferToken(offerToken)
        }
        val params: BillingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(paramsBuilder.build()))
            .build()
        billingClient.launchBillingFlow(activity, params)
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        activeConnectionAttempt.set(null)
        scope.cancel()
        billingClient.endConnection()
    }

    private suspend fun runConnectionAttempts(
        maxAttempts: Int,
        forceInitial: Boolean,
    ): BillingResult {
        var attempt = 0
        var lastResult: BillingResult = serviceDisconnectedResult()
        while (!closed.get() && ((forceInitial && attempt == 0) || !billingClient.isReady) && (attempt < maxAttempts)) {
            attempt++
            val attemptResult: BillingResult? = awaitBillingCallback { complete ->
                val attemptSettled = AtomicBoolean(false)
                billingClient.startConnection(
                    object : BillingClientStateListener {
                        override fun onBillingSetupFinished(billingResult: BillingResult) {
                            if (attemptSettled.compareAndSet(false, true)) {
                                complete(billingResult)
                            }
                        }

                        override fun onBillingServiceDisconnected() {
                            if (attemptSettled.compareAndSet(false, true)) {
                                complete(null)
                            } else if (!closed.get()) {
                                connectionReported.set(false)
                                scheduleReconnect()
                            }
                        }
                    },
                )
            }

            when {
                attemptResult == null -> {
                    lastResult = serviceDisconnectedResult()
                }

                attemptResult.responseCode == BillingClient.BillingResponseCode.OK -> {
                    return attemptResult
                }

                !attemptResult.isRetryable() -> {
                    return attemptResult
                }

                else -> {
                    lastResult = attemptResult
                }
            }

            if (!closed.get() && !billingClient.isReady && (attempt < maxAttempts)) {
                delay(duration = BillingRetryConstants.RETRY_DELAY_SIMPLE_MS.milliseconds)
            }
        }
        return if (!closed.get() && billingClient.isReady) okResult() else lastResult
    }

    /**
     * Reports the current connection once, so the repository recovers purchases after every
     * (re)connection and not twice for one.
     */
    private fun reportConnected() {
        if (closed.get()) return
        if (connectionReported.compareAndSet(false, true)) {
            _connectionEvents.tryEmit(value = BillingRemoteDataSource.ConnectionEvent.Connected)
        }
    }

    private fun scheduleReconnect() {
        if (closed.get()) return
        scope.launch {
            // A successful reconnection is reported by connect(), whichever caller made it.
            val result: BillingResult = ensureConnected()
            if (closed.get()) return@launch
            if ((result.responseCode != BillingClient.BillingResponseCode.OK) && !result.isRetryable()) {
                diagnostics.logBreadcrumb(
                    message = "Billing connection failed without retry",
                    attributes = mapOf("responseCode" to result.responseCode.toString()),
                )
                _connectionEvents.tryEmit(
                    value = BillingRemoteDataSource.ConnectionEvent.Failed(billingResult = result),
                )
            }
        }
    }

    private suspend fun <T> retryBillingCall(
        strategy: BillingRetryStrategy,
        block: suspend () -> BillingCallResult<T>,
    ): BillingCallResult<T> {
        var attempt = 1
        var delayMillis: Long = when (strategy) {
            is BillingRetryStrategy.Simple -> strategy.delayMillis
            is BillingRetryStrategy.Exponential -> strategy.initialDelayMillis
        }

        while (true) {
            val result: BillingCallResult<T> = block()
            val shouldRetry: Boolean = result.billingResult.isRetryable()
            if (!shouldRetry || attempt >= strategy.maxAttempts) {
                return result
            }
            when (strategy) {
                is BillingRetryStrategy.Simple -> delay(duration = strategy.delayMillis.milliseconds)
                is BillingRetryStrategy.Exponential -> {
                    delay(duration = delayMillis.milliseconds)
                    delayMillis = (delayMillis * strategy.factor).toLong()
                        .coerceAtMost(maximumValue = strategy.maxDelayMillis)
                }
            }
            attempt++
        }
    }

    /**
     * Accepts only the first response for one SDK request, including when a timeout callback races
     * with another response. Each retry must register a fresh callback. Cancellation wins over late
     * results; Billing provides no cancellation handle for these requests.
     */
    private suspend fun <T> awaitBillingCallback(register: ((T) -> Unit) -> Unit): T =
        suspendCancellableCoroutine { continuation ->
            val completed = AtomicBoolean(false)
            continuation.invokeOnCancellation { completed.set(true) }
            register { result ->
                if (completed.compareAndSet(false, true)) {
                    continuation.resume(result)
                }
            }
        }

    companion object {
        private fun defaultBillingClient(
            context: Context,
            listener: PurchasesUpdatedListener,
        ): BillingClient = BillingClient.newBuilder(context)
            .setListener(listener)
            .enablePendingPurchases(
                PendingPurchasesParams
                    .newBuilder()
                    .enableOneTimeProducts()
                    .build(),
            )
            .enableAutoServiceReconnection()
            .build()

        private fun okResult(): BillingResult = BillingResult.newBuilder()
            .setResponseCode(BillingClient.BillingResponseCode.OK)
            .build()

        private fun serviceDisconnectedResult(): BillingResult = BillingResult.newBuilder()
            .setResponseCode(BillingClient.BillingResponseCode.SERVICE_DISCONNECTED)
            .build()
    }
}
