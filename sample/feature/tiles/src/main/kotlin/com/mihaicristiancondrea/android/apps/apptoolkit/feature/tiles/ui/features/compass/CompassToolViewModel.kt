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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass

import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.SensorRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ToolUsageConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.constants.CompassToolOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.contracts.CompassToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.states.CompassToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

/**
 * Shows the compass heading. The route starts the sensor when the app comes to the foreground and
 * stops it when it leaves, so the sensor never runs in the background. The compass is used by
 * looking at it, so use is reported once the sheet has stayed open.
 */
class CompassToolViewModel(
    private val repository: SensorRepository,
    telemetryRepository: TelemetryRepository,
    reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<CompassToolUiState, CompassToolEvent>(
    initialState = CompassToolUiState(),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.QUICK_TOOLS.name,
    viewModelName = "CompassToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.COMPASS,
        reviewReadiness = reviewReadiness,
    )
    private var sensorJob: Job? = null
    private var watchJob: Job? = null

    override fun handleEvent(event: CompassToolEvent) {
        when (event) {
            CompassToolEvent.Open -> open()
            CompassToolEvent.StartSensor -> startSensor()
            CompassToolEvent.StopSensor -> stopSensor()
            CompassToolEvent.Dismiss -> dismiss()
        }
    }

    private fun open() {
        watchJob = watchJob.restart {
            launchReport(action = CompassToolOperationNames.OPEN) {
                delay(ToolUsageConstants.WATCHED_USE_DELAY)
                usage.markUsed()
            }
        }
    }

    private fun startSensor() {
        sensorJob = sensorJob.restart {
            repository.getCompassAzimuth().collectReport(action = CompassToolOperationNames.OBSERVE_AZIMUTH) { azimuth ->
                setState { copy(azimuth = azimuth) }
            }
        }
    }

    private fun stopSensor() {
        sensorJob?.cancel()
        sensorJob = null
    }

    private fun dismiss() {
        stopSensor()
        watchJob?.cancel()
        watchJob = null
        usage.endSession()
    }
}
