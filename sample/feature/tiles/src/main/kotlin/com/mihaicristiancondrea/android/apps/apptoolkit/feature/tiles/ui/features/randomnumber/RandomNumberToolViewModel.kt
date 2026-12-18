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

import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import androidx.lifecycle.SavedStateHandle

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.contracts.RandomNumberToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.states.RandomNumberToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.validators.randomNumberRangeOrNull
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import kotlin.random.Random
import kotlin.random.nextLong

class RandomNumberToolViewModel(
    telemetryRepository: TelemetryRepository,
    private val random: Random = Random.Default,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<RandomNumberToolUiState, RandomNumberToolEvent>(
    initialState = RandomNumberToolUiState(minimum = savedStateHandle["minimum"] ?: "1", maximum = savedStateHandle["maximum"] ?: "100", result = savedStateHandle["result"]),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.MEASURE.name,
    viewModelName = "RandomNumberToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.RANDOM_NUMBER,
        reviewReadiness = reviewReadiness,
    )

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

    /** Checks the entered bounds, shows whether they are invalid and returns the range, if any. */
    private fun validateRange(): LongRange? {
        val range: LongRange? = randomNumberRangeOrNull(
            minimum = currentState.minimum,
            maximum = currentState.maximum,
        )
        setState { copy(invalidInput = range == null) }
        return range
    }
}
