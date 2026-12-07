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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.models.ReviewOutcome
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class InAppReviewAnalyticsTest {

    private val telemetry = FakeTelemetryRepository()

    @Test
    fun `a review request reports its trigger and outcome`() {
        val event = inAppReviewEvent(trigger = InAppReviewAnalytics.Triggers.USER, outcome = ReviewOutcome.Launched)

        assertEquals("in_app_review", event.name)
        assertEquals(
            mapOf("trigger" to AnalyticsValue.Str("user"), "outcome" to AnalyticsValue.Str("launched")),
            event.params,
        )
    }

    @Test
    fun `every outcome has its own value`() {
        assertEquals(
            listOf("launched", "not_eligible", "unavailable", "failed"),
            listOf(ReviewOutcome.Launched, ReviewOutcome.NotEligible, ReviewOutcome.Unavailable, ReviewOutcome.Failed)
                .map { it.analyticsOutcome },
        )
    }

    @Test
    fun `an automatic request that was not eligible is not reported, a person's request always is`() {
        telemetry.logInAppReview(trigger = InAppReviewAnalytics.Triggers.AUTOMATIC, outcome = ReviewOutcome.NotEligible)
        telemetry.logInAppReview(trigger = InAppReviewAnalytics.Triggers.AUTOMATIC, outcome = ReviewOutcome.Launched)
        telemetry.logInAppReview(trigger = InAppReviewAnalytics.Triggers.USER, outcome = ReviewOutcome.NotEligible)

        assertEquals(
            listOf("launched", "not_eligible"),
            telemetry.loggedEvents.map { (it.params.getValue("outcome") as AnalyticsValue.Str).value },
        )
    }
}
