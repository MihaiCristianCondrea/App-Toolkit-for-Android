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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.mappers

import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models.PurchaseResult

private val RETRYABLE_RESPONSE_CODES: Set<Int> = setOf(
    BillingClient.BillingResponseCode.NETWORK_ERROR,
    BillingClient.BillingResponseCode.SERVICE_DISCONNECTED,
    BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
    BillingClient.BillingResponseCode.ERROR,
)

/** Whether this [BillingResult] represents a transient Play Billing failure worth retrying. */
internal fun BillingResult.isRetryable(): Boolean = responseCode in RETRYABLE_RESPONSE_CODES

/** Maps Play's response to a user-facing reason and preserves its debug message for diagnostics. */
internal fun BillingResult.toFailureResult(): PurchaseResult.Failed {
    val reason: PurchaseResult.Failed.Reason = when (responseCode) {
        BillingClient.BillingResponseCode.NETWORK_ERROR,
        BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
        BillingClient.BillingResponseCode.SERVICE_DISCONNECTED,
        -> PurchaseResult.Failed.Reason.NETWORK

        BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
        BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED,
        -> PurchaseResult.Failed.Reason.BILLING_UNAVAILABLE

        BillingClient.BillingResponseCode.ITEM_UNAVAILABLE,
        BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED,
        BillingClient.BillingResponseCode.ITEM_NOT_OWNED,
        -> PurchaseResult.Failed.Reason.ITEM_UNAVAILABLE

        else -> PurchaseResult.Failed.Reason.UNKNOWN
    }
    return PurchaseResult.Failed(reason = reason, debugMessage = debugMessage)
}
