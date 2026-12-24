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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter

import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.CounterRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.constants.CounterToolOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.contracts.CounterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.states.CounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel

/**
 * Shows the count shared with the Counter Quick Settings tile, so closing the sheet keeps it. The
 * stored count is followed for the ViewModel's lifetime, which costs nothing between changes.
 */
class CounterToolViewModel(
    private val repository: CounterRepository,
    telemetryRepository: TelemetryRepository,
    reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<CounterToolUiState, CounterToolEvent>(
    initialState = CounterToolUiState(),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.MEASURE.name,
    viewModelName = "CounterToolViewModel",
) {
    private val usage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.COUNTER,
        reviewReadiness = reviewReadiness,
    )

    init {
        observeCount()
    }

    override fun handleEvent(event: CounterToolEvent) {
        when (event) {
            CounterToolEvent.Increment -> increment()
            CounterToolEvent.Decrement -> decrement()
            CounterToolEvent.Reset -> reset()
            CounterToolEvent.Dismiss -> usage.endSession()
        }
    }

    private fun observeCount() {
        repository.count.collectReport(action = CounterToolOperationNames.OBSERVE_COUNT) { count ->
            setState { copy(count = count) }
        }
    }

    private fun increment() {
        launchReport(action = CounterToolOperationNames.INCREMENT) {
            repository.increment()
            usage.markUsed()
        }
    }

    private fun decrement() {
        launchReport(action = CounterToolOperationNames.DECREMENT) {
            repository.decrement()
            usage.markUsed()
        }
    }

    private fun reset() {
        launchReport(action = CounterToolOperationNames.RESET) {
            repository.reset()
        }
    }
}
