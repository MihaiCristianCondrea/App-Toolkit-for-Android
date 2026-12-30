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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.BreathingPhase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.BreathingState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchCapabilities
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchPreset
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.BreathingRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.TorchRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.WaterEjectRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.ControlTorchUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.OpenToolSheets
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing.BreathingToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing.contracts.BreathingToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.FlashDimmerToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.contracts.FlashDimmerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.MorseToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.contracts.MorseToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.watereject.WaterEjectToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.watereject.contracts.WaterEjectToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.NoOpTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.StandardDispatcherExtension
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ToolReviewReadinessTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = StandardDispatcherExtension()
    }

    private fun advance() = dispatcherExtension.testDispatcher.scheduler.advanceUntilIdle()

    @Test
    fun `opening and closing a tool sheet without meaningful use does not qualify`() {
        val readiness = ToolReviewReadiness()
        val sheets = OpenToolSheets(reviewReadiness = readiness)

        assertFalse(readiness.isReady.value)

        sheets.opened(ToolkitTileIds.UNIT_CONVERTER)
        assertFalse(readiness.isReady.value)

        sheets.closed(ToolkitTileIds.UNIT_CONVERTER)
        assertFalse(readiness.isReady.value)
    }

    /** Readiness does not depend on telemetry, so it is tracked with NoOpTelemetryRepository. */
    @Test
    fun `meaningful use inside a sheet becomes ready only after dismissing the sheet`() {
        val readiness = ToolReviewReadiness()
        val sheets = OpenToolSheets(reviewReadiness = readiness)
        val tracker = ToolUsageTracker(
            telemetryRepository = NoOpTelemetryRepository,
            toolId = ToolkitTileIds.UNIT_CONVERTER,
            openSheets = sheets,
            reviewReadiness = readiness,
        )

        sheets.opened(ToolkitTileIds.UNIT_CONVERTER)
        tracker.markUsed()
        assertFalse(readiness.isReady.value)

        sheets.closed(ToolkitTileIds.UNIT_CONVERTER)
        assertTrue(readiness.isReady.value)
    }

    @Test
    fun `card-level meaningful use without an open sheet becomes ready immediately`() {
        val readiness = ToolReviewReadiness()
        val sheets = OpenToolSheets(reviewReadiness = readiness)
        val diceTracker = ToolUsageTracker(
            telemetryRepository = NoOpTelemetryRepository,
            toolId = ToolkitTileIds.DICE_ROLL,
            openSheets = sheets,
            reviewReadiness = readiness,
        )

        diceTracker.markUsed()
        assertTrue(readiness.isReady.value)
    }

    @Test
    fun `active water eject operation suppresses review readiness until finished or stopped`() =
        runTest(dispatcherExtension.testDispatcher) {
            val readiness = ToolReviewReadiness()
            val cycleGate = CompletableDeferred<Unit>()
            val repository = object : WaterEjectRepository {
                override suspend fun playCycle(onSecond: (Int) -> Unit) {
                    onSecond(29)
                    cycleGate.await()
                }
            }
            val viewModel = WaterEjectToolViewModel(
                repository = repository,
                telemetryRepository = NoOpTelemetryRepository,
                reviewReadiness = readiness,
            )

            viewModel.onEvent(event = WaterEjectToolEvent.Start)
            advance()
            assertFalse(readiness.isReady.value)

            cycleGate.complete(Unit)
            advance()
            assertTrue(readiness.isReady.value)
        }

    @Test
    fun `active sos or morse playback suppresses review readiness until stopped`() =
        runTest(dispatcherExtension.testDispatcher) {
            val readiness = ToolReviewReadiness()
            val playback = MutableStateFlow(value = MorsePlaybackState(isAvailable = true))
            val repository = object : MorseRepository {
                override val state: StateFlow<MorsePlaybackState> = playback
                override fun previewCode(message: String): String = "... --- ..."
                override suspend fun start(message: String): Boolean {
                    playback.value = MorsePlaybackState(isAvailable = true, isActive = true, message = message)
                    return true
                }

                override suspend fun stop() {
                    playback.value = MorsePlaybackState(isAvailable = true, isActive = false)
                }
            }
            val viewModel = MorseToolViewModel(
                repository = repository,
                telemetryRepository = NoOpTelemetryRepository,
                reviewReadiness = readiness,
                savedStateHandle = SavedStateHandle(),
            )

            viewModel.onEvent(event = MorseToolEvent.Toggle)
            advance()
            assertFalse(readiness.isReady.value)

            viewModel.onEvent(event = MorseToolEvent.Toggle)
            advance()
            assertTrue(readiness.isReady.value)
        }

    @Test
    fun `active breathing session suppresses review readiness until dismissed`() =
        runTest(dispatcherExtension.testDispatcher) {
            val readiness = ToolReviewReadiness()
            val breathingFlow = MutableStateFlow(value = BreathingState(phase = BreathingPhase.INHALE))
            val repository = object : BreathingRepository {
                override val breathingState: StateFlow<BreathingState> = breathingFlow
                override fun start() = Unit
                override fun stop() = Unit
            }
            val viewModel = BreathingToolViewModel(
                repository = repository,
                telemetryRepository = NoOpTelemetryRepository,
                reviewReadiness = readiness,
            )

            viewModel.onEvent(event = BreathingToolEvent.Open)
            advance()
            breathingFlow.value = BreathingState(phase = BreathingPhase.HOLD_EMPTY)
            advance()
            assertFalse(readiness.isReady.value)

            viewModel.onEvent(event = BreathingToolEvent.Dismiss)
            advance()
            assertTrue(readiness.isReady.value)
        }

    @Test
    fun `active flashlight dimmer suppresses review readiness until turned off`() =
        runTest(dispatcherExtension.testDispatcher) {
            val readiness = ToolReviewReadiness()
            val torchState = MutableStateFlow(
                value = TorchState(capabilities = TorchCapabilities(isAvailable = true, maximumLevel = 5)),
            )
            val torchRepository = object : TorchRepository {
                override val state: StateFlow<TorchState> = torchState
                override fun setLevel(level: Int) {
                    torchState.value = torchState.value.copy(currentLevel = level)
                }

                override fun applyPreset(preset: TorchPreset) = Unit
                override fun cyclePreset() = Unit
                override fun turnOff() = setLevel(level = 0)
                override fun clearError() = Unit
            }
            val morseRepository = object : MorseRepository {
                override val state: StateFlow<MorsePlaybackState> = MutableStateFlow(value = MorsePlaybackState())
                override fun previewCode(message: String): String = ""
                override suspend fun start(message: String): Boolean = false
                override suspend fun stop() = Unit
            }
            val viewModel = FlashDimmerToolViewModel(
                torchRepository = torchRepository,
                controlTorch = ControlTorchUseCase(torch = torchRepository, morse = morseRepository),
                telemetryRepository = NoOpTelemetryRepository,
                reviewReadiness = readiness,
            )

            viewModel.onEvent(event = FlashDimmerToolEvent.LevelChanged(level = 3))
            advance()
            assertFalse(readiness.isReady.value)

            viewModel.onEvent(event = FlashDimmerToolEvent.LevelChanged(level = 0))
            advance()
            assertTrue(readiness.isReady.value)
        }

    @Test
    fun `isolated trackers and readiness instances do not leak state between tests`() {
        val firstSession = ToolReviewReadiness()
        val secondSession = ToolReviewReadiness()
        val isolatedTracker = ToolUsageTracker(
            telemetryRepository = NoOpTelemetryRepository,
            toolId = ToolkitTileIds.COIN_FLIP,
        )
        val firstTracker = ToolUsageTracker(
            telemetryRepository = NoOpTelemetryRepository,
            toolId = ToolkitTileIds.COIN_FLIP,
            reviewReadiness = firstSession,
        )

        isolatedTracker.markUsed()
        assertFalse(firstSession.isReady.value)
        assertFalse(secondSession.isReady.value)

        firstTracker.markUsed()
        assertTrue(firstSession.isReady.value)
        assertFalse(secondSession.isReady.value)
    }

    @Test
    fun `reset clears meaningful usage and requires fresh usage in a new session`() {
        val readiness = ToolReviewReadiness()
        val tracker = ToolUsageTracker(
            telemetryRepository = NoOpTelemetryRepository,
            toolId = ToolkitTileIds.DICE_ROLL,
            reviewReadiness = readiness,
        )

        tracker.markUsed()
        assertTrue(readiness.isReady.value)

        readiness.reset()
        assertFalse(readiness.isReady.value)

        tracker.endSession()
        tracker.markUsed()
        assertTrue(readiness.isReady.value)
    }
}
