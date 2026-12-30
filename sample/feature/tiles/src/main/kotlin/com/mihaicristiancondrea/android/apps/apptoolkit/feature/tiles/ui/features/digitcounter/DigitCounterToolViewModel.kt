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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases.CountDigitsUseCase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.constants.DigitCounterToolConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.contracts.DigitCounterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.states.DigitCounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel

/** Counts the digits of the typed text on every change, for the tool's sheet and its card. */
class DigitCounterToolViewModel(
    private val countDigits: CountDigitsUseCase,
    telemetryRepository: TelemetryRepository,
    private val savedStateHandle: SavedStateHandle,
    reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<DigitCounterToolUiState, DigitCounterToolEvent>(
    initialState = savedStateHandle.get<String>("text").orEmpty().let { text ->
        DigitCounterToolUiState(text = text, digits = countDigits(text))
    },
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.MEASURE.name,
    viewModelName = "DigitCounterToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.DIGIT_COUNTER,
        reviewReadiness = reviewReadiness,
    )

    override fun handleEvent(event: DigitCounterToolEvent) {
        when (event) {
            is DigitCounterToolEvent.TextChanged -> count(text = event.text)
            DigitCounterToolEvent.Dismiss -> usage.endSession()
        }
    }

    private fun count(text: String) {
        val digits = countDigits(text)
        setState { copy(text = text, digits = digits) }
        savedStateHandle["text"] =
            text.takeIf { it.length <= DigitCounterToolConstants.MAX_SAVED_TEXT_LENGTH }
        if (digits.total > 0) usage.markUsed()
    }
}
