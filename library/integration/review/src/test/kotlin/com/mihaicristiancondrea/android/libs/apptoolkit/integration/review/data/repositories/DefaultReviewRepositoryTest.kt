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

import androidx.datastore.core.CorruptionException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.local.ReviewPreferencesDataSource
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class DefaultReviewRepositoryTest {

    @Test
    fun `read failures translate to StorageException`() = runTest {
        val repository = DefaultReviewRepository(
            preferences = FakeReviewPreferencesDataSource(
                sessionCountReadFailure = IOException("disk"),
                hasPromptedReadFailure = CorruptionException("corrupt"),
            ),
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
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
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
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
        val dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler))
        val existing = StorageException(reason = StorageException.Reason.BUSY)

        val existingRepo = DefaultReviewRepository(
            preferences = FakeReviewPreferencesDataSource(
                sessionCountReadFailure = existing,
                writeFailure = existing,
            ),
            dispatchers = dispatchers,
        )
        assertSame(existing, assertFailsWith<StorageException> { existingRepo.sessionCount().first() })
        assertSame(existing, assertFailsWith<StorageException> { existingRepo.incrementSessionCount() })

        val cancelledRepo = DefaultReviewRepository(
            preferences = FakeReviewPreferencesDataSource(
                sessionCountReadFailure = CancellationException("cancelled"),
                writeFailure = CancellationException("cancelled"),
            ),
            dispatchers = dispatchers,
        )
        assertFailsWith<CancellationException> { cancelledRepo.sessionCount().collect() }
        assertFailsWith<CancellationException> { cancelledRepo.setHasPromptedReview(value = true) }

        val bugRepo = DefaultReviewRepository(
            preferences = FakeReviewPreferencesDataSource(
                hasPromptedReadFailure = IllegalStateException("bug"),
                writeFailure = IllegalArgumentException("bug"),
            ),
            dispatchers = dispatchers,
        )
        assertFailsWith<IllegalStateException> { bugRepo.hasPromptedReview().first() }
        assertFailsWith<IllegalArgumentException> { bugRepo.incrementSessionCount() }
    }

    private class FakeReviewPreferencesDataSource(
        sessionCountReadFailure: Throwable? = null,
        hasPromptedReadFailure: Throwable? = null,
        private val writeFailure: Throwable? = null,
    ) : ReviewPreferencesDataSource {
        override val sessionCount: Flow<Int> = sessionCountReadFailure
            ?.let { failure -> flow { throw failure } }
            ?: MutableStateFlow(0)

        override val hasPromptedReview: Flow<Boolean> = hasPromptedReadFailure
            ?.let { failure -> flow { throw failure } }
            ?: MutableStateFlow(false)

        override suspend fun incrementSessionCount() {
            writeFailure?.let { throw it }
        }

        override suspend fun setHasPromptedReview(value: Boolean) {
            writeFailure?.let { throw it }
        }
    }
}
