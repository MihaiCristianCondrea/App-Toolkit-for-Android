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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.isRetryable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toErrorMessage
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.analytics.ADVANCED_SETTINGS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.constants.AdvancedSettingsOperationNames
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.contracts.AdvancedSettingsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.ui.states.AdvancedSettingsUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Owns developer options visibility.
 *
 * @param developerOptionsUnlocked Emits the current developer options unlock state.
 */
class AdvancedSettingsViewModel(
    telemetryRepository: TelemetryRepository,
    private val developerOptionsUnlocked: Flow<Boolean> = flowOf(value = false),
) : LoggedScreenViewModel<AdvancedSettingsUiState, AdvancedSettingsEvent>(
    initialState = AdvancedSettingsUiState(),
    telemetryRepository = telemetryRepository,
    screenName = ADVANCED_SETTINGS_SCREEN.name,
    viewModelName = "AdvancedSettingsViewModel",
) {
    private var observeJob: Job? = null

    init {
        onEvent(event = AdvancedSettingsEvent.ObserveDeveloperOptions)
    }

    override fun handleEvent(event: AdvancedSettingsEvent) {
        when (event) {
            is AdvancedSettingsEvent.ObserveDeveloperOptions -> observeDeveloperOptions()
        }
    }

    /** Observes unlock state and allows retry after the observation has failed. */
    private fun observeDeveloperOptions() {
        observeJob = observeJob.ifIsActive {
            developerOptionsUnlocked.collectReport(
                action = AdvancedSettingsOperationNames.OBSERVE_DEVELOPER_OPTIONS,
                onError = { error -> showMessage(message = error.toErrorMessage(retryable = error.isRetryable)) },
            ) { isUnlocked ->
                setState { copy(developerOptionsUnlocked = isUnlocked) }
            }
        }
    }

}
