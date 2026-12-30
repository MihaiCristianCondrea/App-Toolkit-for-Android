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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.RulerConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerSettings
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.RulerRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.RulerStateConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.constants.RulerToolOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel

/**
 * Owns the ruler's reading, range and calibration draft, and saves its calibration and set-up.
 *
 * The set-up changes the moment it is chosen and is saved straight away; the calibration is saved
 * when the slider is let go, and until then survives process death as a draft.
 */
class RulerToolViewModel(
    private val repository: RulerRepository,
    telemetryRepository: TelemetryRepository,
    private val savedStateHandle: SavedStateHandle,
    reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<RulerToolUiState, RulerToolEvent>(
    initialState = RulerToolUiState(
        scale = savedStateHandle[RulerStateConstants.DRAFT_SCALE] ?: 1f,
        marker = savedStateHandle[RulerStateConstants.MARKER] ?: 0.5f,
        start = savedStateHandle[RulerStateConstants.START] ?: 0f,
        end = savedStateHandle[RulerStateConstants.END] ?: 0.5f,
    ),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.QUICK_TOOLS.name,
    viewModelName = "RulerToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.RULER,
        reviewReadiness = reviewReadiness,
    )

    init {
        repository.scale.collectReport(action = RulerToolOperationNames.LOAD, onError = { setState { copy(saveFailed = true) } }) { scale ->
            if (!savedStateHandle.contains(RulerStateConstants.DRAFT_SCALE)) setState { copy(scale = scale) }
        }
        repository.settings.collectReport(action = RulerToolOperationNames.LOAD_SETTINGS) { settings ->
            setState { copy(settings = settings) }
        }
    }

    override fun handleEvent(event: RulerToolEvent) {
        when (event) {
            is RulerToolEvent.MarkerMoved -> {
                if (!event.position.isFinite()) return
                setState { copy(marker = event.position.coerceIn(0f, 1f)) }
                usage.markUsed()
            }
            is RulerToolEvent.RangeChanged -> {
                if (!event.start.isFinite() || !event.end.isFinite()) return
                setState { copy(start = event.start.coerceIn(0f, 1f), end = event.end.coerceIn(event.start.coerceIn(0f, 1f), 1f)) }
                usage.markUsed()
            }
            is RulerToolEvent.ScaleChanged -> {
                if (!event.scale.isFinite()) return
                setState { copy(scale = event.scale.coerceIn(0.5f, 2f), saveFailed = false) }
                savedStateHandle[RulerStateConstants.DRAFT_SCALE] = currentState.scale
            }
            RulerToolEvent.SaveScale -> saveScale()
            RulerToolEvent.ResetScale -> {
                setState { copy(scale = 1f, saveFailed = false) }
                saveScale()
            }
            is RulerToolEvent.AdvancedChanged -> updateSettings { copy(advanced = event.advanced) }
            is RulerToolEvent.UnitsSelected -> updateSettings { copy(units = event.units) }
            is RulerToolEvent.EdgeSelected -> updateSettings { copy(edge = event.edge) }
            is RulerToolEvent.CountFromEndChanged -> updateSettings { copy(countFromEnd = event.countFromEnd) }
            is RulerToolEvent.InchDivisionsSelected -> {
                if (event.divisions !in RulerConstants.INCH_DIVISIONS) return
                updateSettings { copy(inchDivisions = event.divisions) }
            }
            RulerToolEvent.Dismiss -> usage.endSession()
        }
        savedStateHandle[RulerStateConstants.MARKER] = currentState.marker
        savedStateHandle[RulerStateConstants.START] = currentState.start
        savedStateHandle[RulerStateConstants.END] = currentState.end
    }

    private fun saveScale() {
        val scale = currentState.scale
        launchReport(action = RulerToolOperationNames.SAVE, onError = { setState { copy(saveFailed = true) } }) {
            repository.saveScale(scale)
            savedStateHandle.remove<Float>(RulerStateConstants.DRAFT_SCALE)
        }
    }

    private fun updateSettings(change: RulerSettings.() -> RulerSettings) {
        setState { copy(settings = settings.change(), saveFailed = false) }
        val settings = currentState.settings
        launchReport(action = RulerToolOperationNames.SAVE_SETTINGS, onError = { setState { copy(saveFailed = true) } }) {
            repository.saveSettings(settings)
        }
    }
}
