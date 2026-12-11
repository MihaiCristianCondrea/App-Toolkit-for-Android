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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories

import android.app.Activity
import androidx.datastore.core.CorruptionException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.local.ReviewPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.remote.ReviewRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.models.ReviewHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.models.ReviewOutcome
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.ForceInAppReviewUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultReviewRepositoryTest {

    @Test
    fun `read failures translate to StorageException`() = runTest {
        val repository = DefaultReviewRepository(
            preferences = FakeReviewPreferencesDataSource(
                sessionCountReadFailure = IOException("disk"),
                hasPromptedReadFailure = CorruptionException("corrupt"),
            ),
            remoteDataSource = FakeReviewRemoteDataSource(),
        )

        val sessionError = assertFailsWith<StorageException> { repository.sessionCount().first() }
        assertEquals(StorageException.Reason.FAILED, sessionError.reason)

        val promptedError = assertFailsWith<StorageException> {
            repository.hasPromptedReview().first()
        }
        assertEquals(StorageException.Reason.CORRUPT, promptedError.reason)
    }

    @Test
    fun `write failures translate to StorageException`() = runTest {
        val repository = DefaultReviewRepository(
            preferences = FakeReviewPreferencesDataSource(
                writeFailure = IOException("disk full"),
            ),
            remoteDataSource = FakeReviewRemoteDataSource(),
        )

        val incrementError = assertFailsWith<StorageException> {
            repository.incrementSessionCount()
        }
        assertEquals(StorageException.Reason.FAILED, incrementError.reason)

        val promptedError = assertFailsWith<StorageException> {
            repository.setHasPromptedReview(value = true)
        }
        assertEquals(StorageException.Reason.FAILED, promptedError.reason)
    }

    @Test
    fun `existing StorageException cancellation and programming errors pass through unchanged`() = runTest {
        val existing = StorageException(reason = StorageException.Reason.BUSY)

        val existingRepo = DefaultReviewRepository(
            preferences = FakeReviewPreferencesDataSource(
                sessionCountReadFailure = existing,
                writeFailure = existing,
            ),
            remoteDataSource = FakeReviewRemoteDataSource(),
        )
        assertSame(existing, assertFailsWith<StorageException> { existingRepo.sessionCount().first() })
        assertSame(existing, assertFailsWith<StorageException> { existingRepo.incrementSessionCount() })

        val cancelledRepo = DefaultReviewRepository(
            preferences = FakeReviewPreferencesDataSource(
                sessionCountReadFailure = CancellationException("cancelled"),
                writeFailure = CancellationException("cancelled"),
            ),
            remoteDataSource = FakeReviewRemoteDataSource(),
        )
        assertFailsWith<CancellationException> { cancelledRepo.sessionCount().collect() }
        assertFailsWith<CancellationException> { cancelledRepo.setHasPromptedReview(value = true) }

        val bugRepo = DefaultReviewRepository(
            preferences = FakeReviewPreferencesDataSource(
                hasPromptedReadFailure = IllegalStateException("bug"),
                writeFailure = IllegalArgumentException("bug"),
            ),
            remoteDataSource = FakeReviewRemoteDataSource(),
        )
        assertFailsWith<IllegalStateException> { bugRepo.hasPromptedReview().first() }
        assertFailsWith<IllegalArgumentException> { bugRepo.incrementSessionCount() }
    }

    @Test
    fun `concurrent automatic review requests serialize eligibility and prompt history`() = runTest {
        val preferences = FakeReviewPreferencesDataSource(initialSessionCount = 3)
        val firstLaunchGate = CompletableDeferred<Unit>()
        val remote = FakeReviewRemoteDataSource(
            onLaunchReview = {
                firstLaunchGate.await()
                true
            },
        )
        val repository = DefaultReviewRepository(
            preferences = preferences,
            remoteDataSource = remote,
        )
        val requestUseCase = RequestInAppReviewUseCase(reviewRepository = repository)
        val host = ReviewHost(activity = mockk(relaxed = true))

        val firstRequest = async { requestUseCase(host = host) }
        val secondRequest = async { requestUseCase(host = host) }
        advanceUntilIdle()

        assertEquals(1, remote.availabilityCalls)
        assertEquals(1, remote.launchCalls)

        firstLaunchGate.complete(Unit)
        advanceUntilIdle()

        assertEquals(ReviewOutcome.Launched, firstRequest.await())
        assertEquals(ReviewOutcome.NotEligible, secondRequest.await())
        assertEquals(1, remote.availabilityCalls)
        assertEquals(1, remote.launchCalls)
        assertEquals(1, remote.maxConcurrentCalls)
        assertTrue(preferences.hasPromptedReview.first())
        assertEquals(5, preferences.sessionCount.first())
    }

    @Test
    fun `overlapping automatic and forced review requests do not overlap`() = runTest {
        val preferences = FakeReviewPreferencesDataSource(initialSessionCount = 3)
        val firstLaunchGate = CompletableDeferred<Unit>()
        var launchAttempt = 0
        val remote = FakeReviewRemoteDataSource(
            onLaunchReview = {
                if (launchAttempt++ == 0) {
                    firstLaunchGate.await()
                }
                true
            },
        )
        val repository = DefaultReviewRepository(
            preferences = preferences,
            remoteDataSource = remote,
        )
        val requestUseCase = RequestInAppReviewUseCase(reviewRepository = repository)
        val forceUseCase = ForceInAppReviewUseCase(reviewRepository = repository)
        val host = ReviewHost(activity = mockk(relaxed = true))

        val automatic = async { requestUseCase(host = host) }
        val forced = async { forceUseCase(host = host) }
        advanceUntilIdle()

        assertEquals(1, remote.availabilityCalls)
        assertEquals(1, remote.launchCalls)

        firstLaunchGate.complete(Unit)
        advanceUntilIdle()

        assertEquals(ReviewOutcome.Launched, automatic.await())
        assertEquals(ReviewOutcome.Launched, forced.await())
        assertEquals(2, remote.availabilityCalls)
        assertEquals(2, remote.launchCalls)
        assertEquals(1, remote.maxConcurrentCalls)
        assertTrue(preferences.hasPromptedReview.first())
        assertEquals(4, preferences.sessionCount.first())
    }

    private class FakeReviewPreferencesDataSource(
        initialSessionCount: Int = 0,
        initialHasPrompted: Boolean = false,
        sessionCountReadFailure: Throwable? = null,
        hasPromptedReadFailure: Throwable? = null,
        private val writeFailure: Throwable? = null,
    ) : ReviewPreferencesDataSource {
        private val sessions = MutableStateFlow(initialSessionCount)
        private val prompted = MutableStateFlow(initialHasPrompted)

        override val sessionCount: Flow<Int> = sessionCountReadFailure
            ?.let { failure -> flow { throw failure } }
            ?: sessions

        override val hasPromptedReview: Flow<Boolean> = hasPromptedReadFailure
            ?.let { failure -> flow { throw failure } }
            ?: prompted

        override suspend fun incrementSessionCount() {
            writeFailure?.let { throw it }
            sessions.value += 1
        }

        override suspend fun setHasPromptedReview(value: Boolean) {
            writeFailure?.let { throw it }
            prompted.value = value
        }
    }

    private class FakeReviewRemoteDataSource(
        private val onIsReviewAvailable: suspend (Activity) -> Boolean = { true },
        private val onLaunchReview: suspend (Activity) -> Boolean = { true },
    ) : ReviewRemoteDataSource {
        var availabilityCalls: Int = 0
        var launchCalls: Int = 0
        var activeCalls: Int = 0
        var maxConcurrentCalls: Int = 0

        override suspend fun isReviewAvailable(activity: Activity): Boolean = trackConcurrency {
            availabilityCalls++
            onIsReviewAvailable(activity)
        }

        override suspend fun launchReview(activity: Activity): Boolean = trackConcurrency {
            launchCalls++
            onLaunchReview(activity)
        }

        private suspend fun <T> trackConcurrency(block: suspend () -> T): T {
            activeCalls++
            if (activeCalls > maxConcurrentCalls) {
                maxConcurrentCalls = activeCalls
            }
            return try {
                block()
            } finally {
                activeCalls--
            }
        }
    }
}
