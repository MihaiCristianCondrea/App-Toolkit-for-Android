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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui

import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.constants.MainOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.constants.MainStateConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.contracts.MainEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.states.MainUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.repositories.ConsentRepository
import kotlinx.coroutines.Job

/**
 * Applies stored consent at startup for the sample host activity. The session's UMP consent update
 * is App Toolkit's own (`ConsentSessionStartup`), and Play in-app updates and reviews run at the UI
 * boundary through `InAppUpdateEffect` and `InAppReviewEffect`.
 */
class MainViewModel(
    private val consentRepository: ConsentRepository,
    telemetryRepository: TelemetryRepository,
) : LoggedScreenViewModel<MainUiState, MainEvent>(
    initialState = MainUiState,
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.MAIN.name,
    viewModelName = "MainViewModel",
) {

    private var initialConsentJob: Job? = null

    init {
        onEvent(event = MainEvent.ApplyInitialConsent)
    }

    override fun handleEvent(event: MainEvent) {
        when (event) {
            is MainEvent.ApplyInitialConsent -> applyInitialConsent()
        }
    }

    private fun applyInitialConsent() {
        initialConsentJob = initialConsentJob.restart {
            launchReport(
                action = MainOperationNames.APPLY_INITIAL_CONSENT,
                onError = { error ->
                    breadcrumb(
                        message = "consent_initialization_failed",
                        attributes = mapOf(MainStateConstants.ERROR to error::class.java.simpleName),
                    )
                },
            ) {
                consentRepository.applyInitialConsent()
            }
        }
    }
}
