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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber

import androidx.lifecycle.SavedStateHandle

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.parsers.parseToolLongOrNull
import com.mihaicristiancondrea.android.apps.apptoolkit.core.analytics.models.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.contracts.RandomNumberToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.states.RandomNumberToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.telemetry.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import kotlin.random.Random
import kotlin.random.nextLong

class RandomNumberToolViewModel(
    telemetryRepository: TelemetryRepository,
    private val random: Random = Random.Default,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : LoggedScreenViewModel<RandomNumberToolUiState, RandomNumberToolEvent>(
    initialState = RandomNumberToolUiState(minimum = savedStateHandle["minimum"] ?: "1", maximum = savedStateHandle["maximum"] ?: "100", result = savedStateHandle["result"]),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.NUMBERS.name,
    viewModelName = "RandomNumberToolViewModel",
) {
    private val usage = ToolUsageTracker(telemetryRepository, ToolkitTileIds.RANDOM_NUMBER)

    init { validateRange() }

    override fun handleEvent(event: RandomNumberToolEvent) {
        when (event) {
            is RandomNumberToolEvent.MinimumChanged -> {
                if (event.input.length > 20) return
                setState { copy(minimum = event.input, result = null) }
                validateRange()
            }
            is RandomNumberToolEvent.MaximumChanged -> {
                if (event.input.length > 20) return
                setState { copy(maximum = event.input, result = null) }
                validateRange()
            }
            is RandomNumberToolEvent.PresetSelected -> {
                if (event.maximum !in listOf(2L, 6L, 10L, 100L)) return
                setState { copy(minimum = "1", maximum = event.maximum.toString(), result = null, invalidInput = false) }
            }
            RandomNumberToolEvent.Generate -> {
                val range = validateRange() ?: return
                setState { copy(result = random.nextLong(range)) }
                usage.markUsed()
            }
            RandomNumberToolEvent.Dismiss -> {
                usage.endSession()
            }
        }
        savedStateHandle["minimum"] = currentState.minimum
        savedStateHandle["maximum"] = currentState.maximum
        savedStateHandle["result"] = currentState.result
    }

    private fun validateRange(): LongRange? {
        val minimum = parseToolLongOrNull(input = currentState.minimum)
        val maximum = parseToolLongOrNull(input = currentState.maximum)
        if (minimum == null || maximum == null || minimum > maximum) {
            setState { copy(invalidInput = true) }
            return null
        }
        setState { copy(invalidInput = false) }
        return minimum..maximum
    }
}
