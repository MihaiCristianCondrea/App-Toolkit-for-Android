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

import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.BreathingPhase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.BreathingRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing.constants.BreathingToolOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing.contracts.BreathingToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing.states.BreathingToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.onStart

/**
 * Runs a guided breathing session while the tool's sheet is open. The hold after breathing out
 * closes a cycle, so reaching it is reported as use: one full breath.
 */
class BreathingToolViewModel(
    private val repository: BreathingRepository,
    telemetryRepository: TelemetryRepository,
    private val reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<BreathingToolUiState, BreathingToolEvent>(
    initialState = BreathingToolUiState(),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.QUICK_TOOLS.name,
    viewModelName = "BreathingToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.BREATHING,
        reviewReadiness = reviewReadiness,
    )
    private var sessionJob: Job? = null

    override fun handleEvent(event: BreathingToolEvent) {
        when (event) {
            BreathingToolEvent.Open -> startSession()
            BreathingToolEvent.Dismiss -> stopSession()
        }
    }

    private fun startSession() {
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.BREATHING, active = true)
        sessionJob = sessionJob.restart {
            repository.breathingState
                .onStart { repository.start() }
                .collectReport(action = BreathingToolOperationNames.START_SESSION) { breathing ->
                    setState { copy(breathing = breathing) }
                    if (breathing.phase == BreathingPhase.HOLD_EMPTY) usage.markUsed()
                }
        }
    }

    private fun stopSession() {
        sessionJob?.cancel()
        sessionJob = null
        usage.endSession()
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.BREATHING, active = false)
        launchReport(action = BreathingToolOperationNames.STOP_SESSION) {
            repository.stop()
        }
        setState { BreathingToolUiState() }
    }

    override fun onCleared() {
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.BREATHING, active = false)
        super.onCleared()
    }
}
