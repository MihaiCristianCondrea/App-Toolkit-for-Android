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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.UiMessage
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.isRetry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.contracts.AdvancedSettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.states.AdvancedSettingsUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AdvancedSettingsViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    private val telemetryRepository = FakeTelemetryRepository()

    private fun createViewModel(
        developerOptionsUnlocked: Flow<Boolean> = flowOf(false),
    ): AdvancedSettingsViewModel = AdvancedSettingsViewModel(
        telemetryRepository = telemetryRepository,
        developerOptionsUnlocked = developerOptionsUnlocked,
    )

    private fun advance() = dispatcherExtension.testDispatcher.scheduler.advanceUntilIdle()

    private fun AdvancedSettingsViewModel.onlyMessage(): UiMessage = messages.value.single()

    @Test
    fun `the page opens idle with the developer options hidden and no message`() =
        runTest(dispatcherExtension.testDispatcher) {
            val viewModel = createViewModel()
            advance()

            assertEquals(AdvancedSettingsUiState(), viewModel.state.value)
            assertTrue(viewModel.messages.value.isEmpty())
        }

    @Test
    fun `the developer options are offered once the easter egg is found`() =
        runTest(dispatcherExtension.testDispatcher) {
            val unlocked = MutableStateFlow(false)
            val viewModel = createViewModel(developerOptionsUnlocked = unlocked)
            advance()
            assertFalse(viewModel.state.value.developerOptionsUnlocked)

            unlocked.value = true
            advance()

            assertTrue(viewModel.state.value.developerOptionsUnlocked)
        }

    @Test
    fun `retry resumes unlock observation without discarding the last value`() =
        runTest(dispatcherExtension.testDispatcher) {
            val unlocked = MutableStateFlow(false)
            var firstRead = true
            val viewModel = createViewModel(
                developerOptionsUnlocked = flow {
                    if (firstRead) {
                        firstRead = false
                        emit(true)
                        throw StorageException(reason = StorageException.Reason.FAILED)
                    }
                    emitAll(unlocked)
                },
            )
            advance()

            assertTrue(viewModel.state.value.developerOptionsUnlocked)
            val message = viewModel.onlyMessage()
            assertTrue(message.isRetry)

            viewModel.messageShown(message.id)
            viewModel.onEvent(event = AdvancedSettingsEvent.ObserveDeveloperOptions)
            advance()
            assertFalse(viewModel.state.value.developerOptionsUnlocked)

            unlocked.value = true
            advance()
            assertTrue(viewModel.state.value.developerOptionsUnlocked)
            assertTrue(viewModel.messages.value.isEmpty())
        }

    @Test
    fun `a non-retryable unlock failure omits the retry action`() =
        runTest(dispatcherExtension.testDispatcher) {
            val viewModel = createViewModel(
                developerOptionsUnlocked = flow {
                    throw StorageException(reason = StorageException.Reason.CORRUPT)
                },
            )
            advance()

            val message = viewModel.onlyMessage()
            assertTrue(message.isError)
            assertNull(message.actionLabel)
        }

    @Test
    fun `requesting unlock observation while already active keeps the single collector`() =
        runTest(dispatcherExtension.testDispatcher) {
            val unlocked = MutableStateFlow(value = false)
            var subscriptions = 0
            val viewModel = createViewModel(
                developerOptionsUnlocked = flow {
                    subscriptions += 1
                    emitAll(flow = unlocked)
                },
            )
            advance()

            viewModel.onEvent(event = AdvancedSettingsEvent.ObserveDeveloperOptions)
            advance()

            assertEquals(1, subscriptions)
        }

}
