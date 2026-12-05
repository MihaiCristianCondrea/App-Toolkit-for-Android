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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.BreathingPhase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.BreathingState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.BreathingRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing.contracts.BreathingToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.StandardDispatcherExtension
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BreathingToolViewModelTest {
    companion object {
        @JvmField
        @RegisterExtension
        val dispatcher = StandardDispatcherExtension()
    }

    @Test
    fun `dismiss resets state and fast reopen keeps the new session running`() =
        runTest(dispatcher.testDispatcher) {
            val telemetry = FakeTelemetryRepository()
            val repository = RecordingBreathingRepository()
            val viewModel = BreathingToolViewModel(
                repository = repository,
                telemetryRepository = telemetry,
            )

            try {
                viewModel.onEvent(event = BreathingToolEvent.Open)
                runCurrent()
                assertTrue(repository.active)
                assertEquals(BreathingPhase.PREPARING, viewModel.state.value.breathing.phase)
                assertEquals(0, telemetry.completedBreathingSessions())

                repository.breathingState.value = BreathingState(phase = BreathingPhase.HOLD_EMPTY)
                runCurrent()
                repository.breathingState.value = BreathingState(
                    phase = BreathingPhase.HOLD_EMPTY,
                    secondsLeft = 1,
                )
                runCurrent()
                assertEquals(1, telemetry.completedBreathingSessions())

                viewModel.onEvent(event = BreathingToolEvent.Dismiss)
                runCurrent()
                assertFalse(repository.active)
                assertEquals(BreathingState(), viewModel.state.value.breathing)

                viewModel.onEvent(event = BreathingToolEvent.Open)
                runCurrent()
                viewModel.onEvent(event = BreathingToolEvent.Dismiss)
                viewModel.onEvent(event = BreathingToolEvent.Open)
                runCurrent()
                assertTrue(repository.active)
                assertEquals(BreathingPhase.PREPARING, viewModel.state.value.breathing.phase)

                repository.breathingState.value = BreathingState(phase = BreathingPhase.HOLD_EMPTY)
                runCurrent()
                assertEquals(2, telemetry.completedBreathingSessions())
            } finally {
                viewModel.onEvent(event = BreathingToolEvent.Dismiss)
                runCurrent()
            }
        }

    private fun FakeTelemetryRepository.completedBreathingSessions(): Int =
        loggedEvents.count { it.name == ToolGa4Contract.EventName.TOOL_USED }

    private class RecordingBreathingRepository : BreathingRepository {
        override val breathingState = MutableStateFlow(BreathingState())

        var active = false
            private set

        override fun start() {
            active = true
            breathingState.value = BreathingState(phase = BreathingPhase.PREPARING)
        }

        override fun stop() {
            active = false
            breathingState.value = BreathingState()
        }
    }
}
