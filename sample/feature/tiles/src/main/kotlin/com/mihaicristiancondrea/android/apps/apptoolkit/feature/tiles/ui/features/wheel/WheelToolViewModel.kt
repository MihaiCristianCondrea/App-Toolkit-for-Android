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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.contracts.WheelToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.states.WheelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import kotlin.random.Random
import kotlinx.collections.immutable.toImmutableList

class WheelToolViewModel(
    telemetryRepository: TelemetryRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val choose: (Int) -> Int = { Random.nextInt(it) },
    private val reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<WheelToolUiState, WheelToolEvent>(
    initialState = WheelToolUiState(),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.PLAY.name,
    viewModelName = "WheelToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.DECISION_WHEEL,
        reviewReadiness = reviewReadiness,
    )

    init {
        updateChoices(savedStateHandle["choices"] ?: "")
    }

    override fun handleEvent(event: WheelToolEvent) {
        when (event) {
            is WheelToolEvent.ChoicesChanged -> if (!currentState.spinning && event.text.length <= 1000) updateChoices(event.text)
            WheelToolEvent.Spin -> {
                if (!currentState.valid || currentState.spinning) return
                reviewReadiness.setOperationActive(toolId = ToolkitTileIds.DECISION_WHEEL, active = true)
                usage.markUsed()
                val picked = choose(currentState.choices.size)
                val target = 360f - (picked + .5f) * 360f / currentState.choices.size
                setState { copy(spinning = true, winner = choices[picked], target = rotation + 1800f + ((target - rotation % 360f + 360f) % 360f)) }
            }
            WheelToolEvent.Settled -> {
                reviewReadiness.setOperationActive(toolId = ToolkitTileIds.DECISION_WHEEL, active = false)
                setState { copy(spinning = false, rotation = target) }
            }
            WheelToolEvent.Dismiss -> {
                reviewReadiness.setOperationActive(toolId = ToolkitTileIds.DECISION_WHEEL, active = false)
                setState { copy(spinning = false, rotation = target) }
                usage.endSession()
            }
        }
    }

    override fun onCleared() {
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.DECISION_WHEEL, active = false)
        super.onCleared()
    }

    private fun updateChoices(text: String) {
        val choices = text.lineSequence().map(String::trim).filter(String::isNotEmpty).toList().toImmutableList()
        savedStateHandle["choices"] = text
        setState { copy(text = text, choices = choices, winner = null, rotation = 0f, target = 0f) }
    }
}
