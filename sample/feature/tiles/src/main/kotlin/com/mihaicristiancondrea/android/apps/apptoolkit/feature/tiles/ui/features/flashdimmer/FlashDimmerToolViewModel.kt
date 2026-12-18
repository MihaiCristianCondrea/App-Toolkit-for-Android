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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer

import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchPreset
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.TorchRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.ControlTorchUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.constants.FlashDimmerToolOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.contracts.FlashDimmerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.states.FlashDimmerToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel

/**
 * Sets the torch strength through [ControlTorchUseCase], which stops Morse or SOS playback first,
 * and turns the torch off when the sheet closes.
 */
class FlashDimmerToolViewModel(
    private val torchRepository: TorchRepository,
    private val controlTorch: ControlTorchUseCase,
    telemetryRepository: TelemetryRepository,
    private val reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<FlashDimmerToolUiState, FlashDimmerToolEvent>(
    initialState = FlashDimmerToolUiState(torch = torchRepository.state.value),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.QUICK_TOOLS.name,
    viewModelName = "FlashDimmerToolViewModel",
) {
    private var controlJob: kotlinx.coroutines.Job? = null
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.FLASH_DIMMER,
        reviewReadiness = reviewReadiness,
    )

    init {
        observeTorch()
    }

    override fun handleEvent(event: FlashDimmerToolEvent) {
        when (event) {
            is FlashDimmerToolEvent.LevelChanged -> setLevel(event.level)
            is FlashDimmerToolEvent.PresetSelected -> applyPreset(event.preset)
            FlashDimmerToolEvent.Dismiss -> dismiss()
        }
    }

    private fun observeTorch() {
        torchRepository.state.collectReport(action = FlashDimmerToolOperationNames.OBSERVE_TORCH) { torch ->
            reviewReadiness.setOperationActive(toolId = ToolkitTileIds.FLASH_DIMMER, active = torch.isEnabled)
            setState { copy(torch = torch) }
        }
    }

    private fun setLevel(level: Int) {
        controlJob = controlJob.restart {
            launchReport(action = FlashDimmerToolOperationNames.SET_LEVEL) {
                controlTorch.setLevel(level)
                usage.markUsed()
            }
        }
    }

    private fun applyPreset(preset: TorchPreset) {
        controlJob = controlJob.restart {
            launchReport(action = FlashDimmerToolOperationNames.APPLY_PRESET) {
                controlTorch.applyPreset(preset)
                usage.markUsed()
            }
        }
    }

    private fun dismiss() {
        controlJob?.cancel()
        usage.endSession()
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.FLASH_DIMMER, active = false)
        controlJob = launchReport(action = FlashDimmerToolOperationNames.TURN_OFF) {
            controlTorch.turnOff()
        }
    }

    override fun onCleared() {
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.FLASH_DIMMER, active = false)
        super.onCleared()
    }
}
