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
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.constants.BillingRetryConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.BillingCallResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.BillingRetryStrategy
import kotlinx.coroutines.flow.Flow

/**
 * Remote boundary over Google Play's `BillingClient`.
 *
 * Owns client construction, synchronized connection and reconnection, SDK operations with retry
 * and single-resume callback protection, main-thread billing flow launches, and idempotent client
 * teardown.
 */
internal interface BillingRemoteDataSource {

    /** Raw callback payload delivered by `PurchasesUpdatedListener`. */
    data class PurchasesUpdate(
        val billingResult: BillingResult,
        val purchases: List<Purchase>?,
    )

    /** Connection lifecycle notifications produced during setup and service reconnection. */
    sealed interface ConnectionEvent {
        /**
         * The Play Billing service connected or reconnected successfully. Sent once per connection,
         * whatever started it (startup, a reconnection after a disconnect, or [ensureConnected]),
         * so the repository can recover purchases Play delivered while billing was disconnected.
         */
        data object Connected : ConnectionEvent

        /** A reconnect attempt ended with a non-retryable [billingResult]. */
        data class Failed(val billingResult: BillingResult) : ConnectionEvent
    }

    /** Whether the underlying `BillingClient` is connected and ready for requests. */
    val isReady: Boolean

    /** Stream of purchase updates reported by Play Billing. */
    val purchaseUpdates: Flow<PurchasesUpdate>

    /** Stream of connection establishment and terminal failure events. */
    val connectionEvents: Flow<ConnectionEvent>

    /** Starts the initial Play Billing connection if it has not already started. */
    fun startConnection()

    /**
     * Ensures the Play Billing client is connected, sharing any in-flight connection attempt
     * across concurrent callers under a single synchronization mechanism.
     */
    suspend fun ensureConnected(
        maxAttempts: Int = BillingRetryConstants.DEFAULT_MAX_ATTEMPTS,
    ): BillingResult

    /** Queries [productIds] for [productType], retrying transient errors per [retryStrategy]. */
    suspend fun queryProductDetails(
        productIds: List<String>,
        productType: String,
        retryStrategy: BillingRetryStrategy = BillingRetryStrategy.Simple(),
    ): BillingCallResult<List<ProductDetails>>

    /** Queries purchases of [productType], retrying transient errors per [retryStrategy]. */
    suspend fun queryPurchases(
        productType: String,
        retryStrategy: BillingRetryStrategy = BillingRetryStrategy.Exponential(),
    ): BillingCallResult<List<Purchase>>

    /** Consumes the purchase for [purchaseToken], retrying transient errors per [retryStrategy]. */
    suspend fun consumePurchase(
        purchaseToken: String,
        retryStrategy: BillingRetryStrategy = BillingRetryStrategy.Exponential(),
    ): BillingCallResult<Unit>

    /** Acknowledges the purchase for [purchaseToken], retrying transient errors per [retryStrategy]. */
    suspend fun acknowledgePurchase(
        purchaseToken: String,
        retryStrategy: BillingRetryStrategy = BillingRetryStrategy.Exponential(),
    ): BillingCallResult<Unit>

    /** Launches Google Play's billing flow on the main dispatcher. */
    suspend fun launchBillingFlow(
        activity: Activity,
        details: ProductDetails,
        offerToken: String?,
    ): BillingResult

    /** Cancels background operations and ends the `BillingClient` connection at most once. */
    fun close()
}
