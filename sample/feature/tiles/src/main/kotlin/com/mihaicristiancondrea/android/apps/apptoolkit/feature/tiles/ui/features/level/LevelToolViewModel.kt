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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.SensorRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.ReadLevelUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ToolUsageConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.constants.LevelToolOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.contracts.LevelToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelUnit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.states.LevelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

/**
 * Shows how the phone lies for the Bubble Level tool, in the picked unit. The route starts the sensor when the app comes to
 * the foreground and stops it when it leaves, so the sensor never runs in the background. The level
 * is used by looking at it, so use is reported once the sheet has stayed open.
 */
class LevelToolViewModel(
    private val repository: SensorRepository,
    private val readLevel: ReadLevelUseCase,
    telemetryRepository: TelemetryRepository,
    private val savedStateHandle: SavedStateHandle,
    reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<LevelToolUiState, LevelToolEvent>(
    initialState = LevelToolUiState(
        unit = LevelUnit.entries.find { it.name == savedStateHandle["unit"] } ?: LevelUnit.Degrees,
    ),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.QUICK_TOOLS.name,
    viewModelName = "LevelToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.BUBBLE_LEVEL,
        reviewReadiness = reviewReadiness,
    )
    private var sensorJob: Job? = null
    private var watchJob: Job? = null

    override fun handleEvent(event: LevelToolEvent) {
        when (event) {
            LevelToolEvent.Open -> open()
            LevelToolEvent.StartSensor -> startSensor()
            LevelToolEvent.StopSensor -> stopSensor()
            is LevelToolEvent.UnitSelected -> selectUnit(unit = event.unit)
            LevelToolEvent.Dismiss -> dismiss()
        }
    }

    private fun open() {
        watchJob = watchJob.restart {
            launchReport(action = LevelToolOperationNames.OPEN) {
                delay(ToolUsageConstants.WATCHED_USE_DELAY)
                usage.markUsed()
            }
        }
    }

    private fun startSensor() {
        sensorJob = sensorJob.restart {
            repository.getUpDirection().collectReport(action = LevelToolOperationNames.OBSERVE_ORIENTATION) { up ->
                setState { copy(reading = readLevel(up = up, last = reading)) }
            }
        }
    }

    private fun stopSensor() {
        sensorJob?.cancel()
        sensorJob = null
    }

    private fun selectUnit(unit: LevelUnit) {
        savedStateHandle["unit"] = unit.name
        setState { copy(unit = unit) }
    }

    private fun dismiss() {
        stopSensor()
        watchJob?.cancel()
        watchJob = null
        usage.endSession()
    }
}
