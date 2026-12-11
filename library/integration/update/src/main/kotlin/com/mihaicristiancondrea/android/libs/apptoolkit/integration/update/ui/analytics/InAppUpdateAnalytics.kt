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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.AnalyticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult

/**
 * The `in_app_update` event: an update Google Play offered, and what became of the request.
 *
 * Only the answers that mean an update exists are reported: `started` (the update flow was shown),
 * `not_allowed` (an update exists but cannot be installed in the app) and `failed`. No update, or a
 * host that was not ready, says nothing about updates, and Firebase's automatic `app_update` event
 * already counts installed updates.
 */
object InAppUpdateAnalytics {
    const val EVENT: String = "in_app_update"

    object Params {
        /** `started`, `not_allowed` or `failed`. */
        const val OUTCOME: String = "outcome"
    }
}

/** The `outcome` of this result, or null for a result that is not reported. */
val InAppUpdateResult.analyticsOutcome: String?
    get() = when (this) {
        InAppUpdateResult.Started -> "started"
        InAppUpdateResult.NotAllowed -> "not_allowed"
        InAppUpdateResult.Failed -> "failed"
        InAppUpdateResult.NotAvailable,
        InAppUpdateResult.HostUnavailable,
        -> null
    }

/** The `in_app_update` event for [result], or null when [result] is not reported. */
fun inAppUpdateEvent(result: InAppUpdateResult): AnalyticsEvent? = result.analyticsOutcome?.let { outcome ->
    AnalyticsEvent(
        name = InAppUpdateAnalytics.EVENT,
        params = mapOf(InAppUpdateAnalytics.Params.OUTCOME to AnalyticsValue.Str(outcome)),
    )
}

/** Reports [result] when it says an update exists; see [InAppUpdateAnalytics]. */
fun AnalyticsReporter.logInAppUpdate(result: InAppUpdateResult) {
    inAppUpdateEvent(result = result)?.let(::logEvent)
}
