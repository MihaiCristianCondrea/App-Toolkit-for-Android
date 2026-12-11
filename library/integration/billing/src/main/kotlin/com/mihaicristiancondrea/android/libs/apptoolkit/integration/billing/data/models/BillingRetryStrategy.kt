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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.models

import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.constants.BillingRetryConstants

/** Bounded retry policy used by Play Billing SDK calls. */
internal sealed interface BillingRetryStrategy {
    val maxAttempts: Int

    /** Retries with a fixed delay between transient failures. */
    data class Simple(
        override val maxAttempts: Int = BillingRetryConstants.DEFAULT_MAX_ATTEMPTS,
        val delayMillis: Long = BillingRetryConstants.RETRY_DELAY_SIMPLE_MS,
    ) : BillingRetryStrategy

    /** Retries with exponential backoff capped at [maxDelayMillis]. */
    data class Exponential(
        override val maxAttempts: Int = BillingRetryConstants.DEFAULT_MAX_ATTEMPTS,
        val initialDelayMillis: Long = BillingRetryConstants.RETRY_DELAY_EXPONENTIAL_MS,
        val factor: Double = 2.0,
        val maxDelayMillis: Long = BillingRetryConstants.RETRY_MAX_DELAY_MS,
    ) : BillingRetryStrategy
}
