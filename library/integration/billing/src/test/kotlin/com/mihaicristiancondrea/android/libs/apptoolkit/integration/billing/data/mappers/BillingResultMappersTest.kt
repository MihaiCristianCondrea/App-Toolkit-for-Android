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
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BillingResultMappersTest {

    @Test
    fun `isRetryable returns true only for transient response codes`() {
        val retryableCodes = listOf(
            BillingClient.BillingResponseCode.NETWORK_ERROR,
            BillingClient.BillingResponseCode.SERVICE_DISCONNECTED,
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
            BillingClient.BillingResponseCode.ERROR,
        )
        val nonRetryableCodes = listOf(
            BillingClient.BillingResponseCode.OK,
            BillingClient.BillingResponseCode.USER_CANCELED,
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
            BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED,
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE,
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED,
            BillingClient.BillingResponseCode.ITEM_NOT_OWNED,
            BillingClient.BillingResponseCode.DEVELOPER_ERROR,
        )

        retryableCodes.forEach { code ->
            assertTrue(billingResult(code = code).isRetryable(), "Expected code $code to be retryable")
        }
        nonRetryableCodes.forEach { code ->
            assertFalse(billingResult(code = code).isRetryable(), "Expected code $code not to be retryable")
        }
    }

    @Test
    fun `toFailureResult maps response groups and preserves debug message`() {
        val networkCodes = listOf(
            BillingClient.BillingResponseCode.NETWORK_ERROR,
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
            BillingClient.BillingResponseCode.SERVICE_DISCONNECTED,
        )
        networkCodes.forEach { code ->
            val result = billingResult(code = code, debugMessage = "net-$code").toFailureResult()
            assertEquals(PurchaseResult.Failed.Reason.NETWORK, result.reason)
            assertEquals("net-$code", result.debugMessage)
        }

        val unavailableCodes = listOf(
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
            BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED,
        )
        unavailableCodes.forEach { code ->
            val result = billingResult(code = code, debugMessage = "unavail-$code").toFailureResult()
            assertEquals(PurchaseResult.Failed.Reason.BILLING_UNAVAILABLE, result.reason)
            assertEquals("unavail-$code", result.debugMessage)
        }

        val itemCodes = listOf(
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE,
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED,
            BillingClient.BillingResponseCode.ITEM_NOT_OWNED,
        )
        itemCodes.forEach { code ->
            val result = billingResult(code = code, debugMessage = "item-$code").toFailureResult()
            assertEquals(PurchaseResult.Failed.Reason.ITEM_UNAVAILABLE, result.reason)
            assertEquals("item-$code", result.debugMessage)
        }

        val unknownResult = billingResult(
            code = BillingClient.BillingResponseCode.DEVELOPER_ERROR,
            debugMessage = "dev error",
        ).toFailureResult()
        assertEquals(PurchaseResult.Failed.Reason.UNKNOWN, unknownResult.reason)
        assertEquals("dev error", unknownResult.debugMessage)
    }

    private fun billingResult(code: Int, debugMessage: String = ""): BillingResult =
        BillingResult.newBuilder()
            .setResponseCode(code)
            .setDebugMessage(debugMessage)
            .build()
}
