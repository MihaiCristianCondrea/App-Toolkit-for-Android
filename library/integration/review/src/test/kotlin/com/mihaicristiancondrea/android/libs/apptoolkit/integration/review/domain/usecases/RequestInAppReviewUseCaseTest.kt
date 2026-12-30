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

import android.app.Activity
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories.ReviewRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.models.ReviewHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.models.ReviewOutcome
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RequestInAppReviewUseCaseTest {

    private val reviewRepository = mockk<ReviewRepository>(relaxed = true) {
        coEvery { withRequestLock(any<suspend () -> ReviewOutcome>()) } coAnswers {
            firstArg<suspend () -> ReviewOutcome>().invoke()
        }
    }
    private val useCase = RequestInAppReviewUseCase(reviewRepository = reviewRepository)
    private val host = object : ReviewHost {
        override val activity: Activity = mockk()
    }

    @Test
    fun `launches review and marks prompted when eligible`() = runTest {
        every { reviewRepository.sessionCount() } returns flowOf(3)
        every { reviewRepository.hasPromptedReview() } returns flowOf(false)
        coEvery { reviewRepository.isReviewAvailable(host.activity) } returns true
        coEvery { reviewRepository.launchReview(host.activity) } returns true

        val outcome = useCase(host = host)

        assertEquals(ReviewOutcome.Launched, outcome)
        coVerify(exactly = 1) { reviewRepository.launchReview(host.activity) }
        coVerify(exactly = 1) { reviewRepository.setHasPromptedReview(value = true) }
        coVerify(exactly = 1) { reviewRepository.incrementSessionCount() }
    }

    @Test
    fun `skips review when session count below threshold`() = runTest {
        every { reviewRepository.sessionCount() } returns flowOf(2)
        every { reviewRepository.hasPromptedReview() } returns flowOf(false)

        val outcome = useCase(host = host)

        assertEquals(ReviewOutcome.NotEligible, outcome)
        coVerify(exactly = 0) { reviewRepository.launchReview(any()) }
        coVerify(exactly = 1) { reviewRepository.incrementSessionCount() }
    }

    @Test
    fun `skips review when user was already prompted`() = runTest {
        every { reviewRepository.sessionCount() } returns flowOf(3)
        every { reviewRepository.hasPromptedReview() } returns flowOf(true)

        val outcome = useCase(host = host)

        assertEquals(ReviewOutcome.NotEligible, outcome)
        coVerify(exactly = 0) { reviewRepository.launchReview(any()) }
        coVerify(exactly = 1) { reviewRepository.incrementSessionCount() }
    }

    @Test
    fun `reports unavailable when eligible but play cannot serve the flow`() = runTest {
        every { reviewRepository.sessionCount() } returns flowOf(3)
        every { reviewRepository.hasPromptedReview() } returns flowOf(false)
        coEvery { reviewRepository.isReviewAvailable(host.activity) } returns false

        val outcome = useCase(host = host)

        assertEquals(ReviewOutcome.Unavailable, outcome)
        coVerify(exactly = 0) { reviewRepository.launchReview(any()) }
        coVerify(exactly = 0) { reviewRepository.setHasPromptedReview(any()) }
        coVerify(exactly = 1) { reviewRepository.incrementSessionCount() }
    }

    @Test
    fun `does not check availability when the user is not eligible`() = runTest {
        every { reviewRepository.sessionCount() } returns flowOf(2)
        every { reviewRepository.hasPromptedReview() } returns flowOf(false)

        useCase(host = host)

        coVerify(exactly = 0) { reviewRepository.isReviewAvailable(any()) }
    }

    @Test
    fun `reports failure when review launch fails`() = runTest {
        every { reviewRepository.sessionCount() } returns flowOf(3)
        every { reviewRepository.hasPromptedReview() } returns flowOf(false)
        coEvery { reviewRepository.isReviewAvailable(host.activity) } returns true
        coEvery { reviewRepository.launchReview(host.activity) } returns false

        val outcome = useCase(host = host)

        assertEquals(ReviewOutcome.Failed, outcome)
        coVerify(exactly = 1) { reviewRepository.launchReview(host.activity) }
        coVerify(exactly = 0) { reviewRepository.setHasPromptedReview(any()) }
        coVerify(exactly = 1) { reviewRepository.incrementSessionCount() }
    }

    @Test
    fun `cancellation after launch still persists prompted flag and session count`() = runTest {
        every { reviewRepository.sessionCount() } returns flowOf(3)
        every { reviewRepository.hasPromptedReview() } returns flowOf(false)
        coEvery { reviewRepository.isReviewAvailable(host.activity) } returns true

        val launched = CompletableDeferred<Unit>()
        var callerJob: Job? = null
        coEvery { reviewRepository.launchReview(host.activity) } coAnswers {
            launched.complete(Unit)
            callerJob?.cancel()
            true
        }

        var outcome: ReviewOutcome? = null
        callerJob = launch {
            outcome = useCase(host = host)
        }
        launched.await()
        callerJob.join()

        assertEquals(ReviewOutcome.Launched, outcome)
        coVerify(exactly = 1) { reviewRepository.setHasPromptedReview(value = true) }
        coVerify(exactly = 1) { reviewRepository.incrementSessionCount() }
    }

    @Test
    fun `cancellation before launch does not increment session count or mark prompted`() = runTest {
        every { reviewRepository.sessionCount() } returns flowOf(3)
        every { reviewRepository.hasPromptedReview() } returns flowOf(false)

        val checking = CompletableDeferred<Unit>()
        coEvery { reviewRepository.isReviewAvailable(host.activity) } coAnswers {
            checking.complete(Unit)
            awaitCancellation()
        }

        val job = launch {
            useCase(host = host)
        }
        checking.await()
        job.cancel()
        job.join()

        coVerify(exactly = 0) { reviewRepository.launchReview(any()) }
        coVerify(exactly = 0) { reviewRepository.setHasPromptedReview(any()) }
        coVerify(exactly = 0) { reviewRepository.incrementSessionCount() }
    }
}

