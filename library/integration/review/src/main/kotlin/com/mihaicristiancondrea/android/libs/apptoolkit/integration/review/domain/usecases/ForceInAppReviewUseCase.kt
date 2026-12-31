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
     * Play accepted the flow; it does not guarantee a dialog was displayed. The request waits for
     * one that is already running, see [ReviewRepository.withRequestLock].
     */
    suspend operator fun invoke(host: ReviewHost): ReviewOutcome = reviewRepository.withRequestLock {
        when {
            !reviewRepository.isReviewAvailable(activity = host.activity) -> ReviewOutcome.Unavailable
            reviewRepository.launchReview(activity = host.activity) -> ReviewOutcome.Launched
            else -> ReviewOutcome.Failed
        }
    }
}
