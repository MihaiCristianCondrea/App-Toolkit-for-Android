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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local.OnboardingPreferencesDataSource
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultOnboardingRepositoryTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    @Test
    fun `observeOnboardingCompletion reflects data source state`() =
        runTest(context = dispatcherExtension.testDispatcher) {
            val dataSource = FakeOnboardingPreferencesDataSource()
            val repository = DefaultOnboardingRepository(preferences = dataSource)

            assertFalse(repository.observeOnboardingCompletion().first())

            dataSource.saveStartup(isFirstTime = false)
            assertTrue(repository.observeOnboardingCompletion().first())
        }

    @Test
    fun `setOnboardingCompleted updates data source`() =
        runTest(context = dispatcherExtension.testDispatcher) {
            val dataSource = FakeOnboardingPreferencesDataSource()
            val repository = DefaultOnboardingRepository(preferences = dataSource)

            repository.setOnboardingCompleted()
            advanceUntilIdle()

            assertFalse(dataSource.startup.first())
            assertTrue(repository.observeOnboardingCompletion().first())
        }

    @Test
    fun `a failed completion write throws a storage failure`() =
        runTest(context = dispatcherExtension.testDispatcher) {
            val repository = DefaultOnboardingRepository(
                preferences = FailingOnboardingPreferencesDataSource(
                    writeFailure = IOException("disk"),
                ),
            )

            val failure = assertFailsWith<StorageException> { repository.setOnboardingCompleted() }

            assertEquals(StorageException.Reason.FAILED, failure.reason)
        }

    @Test
    fun `a failed completion read throws a storage failure`() =
        runTest(context = dispatcherExtension.testDispatcher) {
            val repository = DefaultOnboardingRepository(
                preferences = FailingOnboardingPreferencesDataSource(
                    readFailure = IOException("disk"),
                ),
            )

            val failure = assertFailsWith<StorageException> {
                repository.observeOnboardingCompletion().first()
            }

            assertEquals(StorageException.Reason.FAILED, failure.reason)
        }

    @Test
    fun `observeOnboardingCompletion preserves existing StorageException cancellation and programming errors`() =
        runTest(context = dispatcherExtension.testDispatcher) {
            val existing = StorageException(reason = StorageException.Reason.CORRUPT)
            val existingRepository = DefaultOnboardingRepository(
                preferences = FailingOnboardingPreferencesDataSource(readFailure = existing),
            )
            assertSame(
                existing,
                assertFailsWith<StorageException> {
                    existingRepository.observeOnboardingCompletion().first()
                },
            )

            val cancelledRepository = DefaultOnboardingRepository(
                preferences = FailingOnboardingPreferencesDataSource(
                    readFailure = CancellationException("cancelled"),
                ),
            )
            assertFailsWith<CancellationException> {
                cancelledRepository.observeOnboardingCompletion().collect()
            }

            val bugRepository = DefaultOnboardingRepository(
                preferences = FailingOnboardingPreferencesDataSource(
                    readFailure = IllegalStateException("bug"),
                ),
            )
            assertFailsWith<IllegalStateException> {
                bugRepository.observeOnboardingCompletion().first()
            }
        }

    private class FakeOnboardingPreferencesDataSource : OnboardingPreferencesDataSource {
        private val state = MutableStateFlow(value = true)
        override val startup = state

        override suspend fun saveStartup(isFirstTime: Boolean) {
            state.emit(value = isFirstTime)
        }
    }

    private class FailingOnboardingPreferencesDataSource(
        private val readFailure: Throwable? = null,
        private val writeFailure: Throwable? = null,
    ) : OnboardingPreferencesDataSource {
        override val startup: Flow<Boolean> = if (readFailure != null) {
            flow { throw readFailure }
        } else {
            MutableStateFlow(value = true)
        }

        override suspend fun saveStartup(isFirstTime: Boolean) {
            writeFailure?.let { throw it }
        }
    }
}
