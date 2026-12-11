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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.AnalyticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.models.ReviewOutcome

/**
 * The `in_app_review` event: what became of a request for Google Play's in-app review.
 *
 * Play does not say whether the review sheet was shown or what the person did, so `launched` means
 * the flow was handed to Play. Compare it with your ratings over time rather than as a conversion.
 */
object InAppReviewAnalytics {
    const val EVENT: String = "in_app_review"

    object Params {
        /** What asked for the review: [Triggers.AUTOMATIC] or [Triggers.USER]. */
        const val TRIGGER: String = "trigger"

        /** `launched`, `not_eligible`, `unavailable` or `failed`. */
        const val OUTCOME: String = "outcome"
    }

    object Triggers {
        /** The app asked on its own, such as after a number of sessions. */
        const val AUTOMATIC: String = "automatic"

        /** The person asked to leave a review, such as from Help. */
        const val USER: String = "user"
    }
}

/** The `outcome` of this review request. */
val ReviewOutcome.analyticsOutcome: String
    get() = when (this) {
        ReviewOutcome.Launched -> "launched"
        ReviewOutcome.NotEligible -> "not_eligible"
        ReviewOutcome.Unavailable -> "unavailable"
        ReviewOutcome.Failed -> "failed"
    }

/** The `in_app_review` event for a request made by [trigger] that ended in [outcome]. */
fun inAppReviewEvent(trigger: String, outcome: ReviewOutcome): AnalyticsEvent = AnalyticsEvent(
    name = InAppReviewAnalytics.EVENT,
    params = mapOf(
        InAppReviewAnalytics.Params.TRIGGER to AnalyticsValue.Str(trigger),
        InAppReviewAnalytics.Params.OUTCOME to AnalyticsValue.Str(outcome.analyticsOutcome),
    ),
)

/**
 * Reports a review request made by [trigger] that ended in [outcome]. An automatic request that
 * was not eligible is not reported: the app checks on every session, so those would only count
 * sessions.
 */
fun AnalyticsReporter.logInAppReview(trigger: String, outcome: ReviewOutcome) {
    if (trigger == InAppReviewAnalytics.Triggers.AUTOMATIC && outcome == ReviewOutcome.NotEligible) return
    logEvent(inAppReviewEvent(trigger = trigger, outcome = outcome))
}
