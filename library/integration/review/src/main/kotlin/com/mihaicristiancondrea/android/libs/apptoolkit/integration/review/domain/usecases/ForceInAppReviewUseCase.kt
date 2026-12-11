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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases

import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories.DefaultReviewRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories.ReviewRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.models.ReviewHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.models.ReviewOutcome

/**
 * Forces the in-app review flow to launch if it is available on the device.
 */
class ForceInAppReviewUseCase(
    private val reviewRepository: ReviewRepository,
) {
    /**
     * Bypasses session throttling but still checks availability. [ReviewOutcome.Launched] means
     * Play accepted the flow; it does not guarantee a dialog was displayed. Concurrent automatic
     * and forced requests sharing a [DefaultReviewRepository] are serialized so they do not
     * overlap or share prepared review tokens.
     */
    suspend operator fun invoke(host: ReviewHost): ReviewOutcome {
        val runRequest: suspend () -> ReviewOutcome = {
            val isAvailable = reviewRepository.isReviewAvailable(activity = host.activity)
            if (!isAvailable) {
                ReviewOutcome.Unavailable
            } else if (reviewRepository.launchReview(activity = host.activity)) {
                ReviewOutcome.Launched
            } else {
                ReviewOutcome.Failed
            }
        }

        return if (reviewRepository is DefaultReviewRepository) {
            reviewRepository.withRequestLock(block = runRequest)
        } else {
            runRequest()
        }
    }
}
