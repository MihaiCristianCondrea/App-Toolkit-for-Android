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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.viewmodels

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toFailed
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.domain.repositories.PermissionsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.analytics.PERMISSIONS_SCREEN
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.constants.PermissionsOperationNames
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.contracts.PermissionsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.states.PermissionsUiState
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job

/** Loads the installed host's permissions and retries failed catalogue reads. */
class PermissionsViewModel(
    private val repository: PermissionsRepository,
    telemetryRepository: TelemetryRepository,
) : LoggedScreenViewModel<PermissionsUiState, PermissionsEvent>(
    initialState = PermissionsUiState(),
    telemetryRepository = telemetryRepository,
    screenName = PERMISSIONS_SCREEN.name,
    viewModelName = "PermissionsViewModel",
) {
    private var loadJob: Job? = null

    init {
        onEvent(event = PermissionsEvent.Load)
    }

    override fun handleEvent(event: PermissionsEvent) {
        when (event) {
            is PermissionsEvent.Load -> loadPermissions()
        }
    }

    private fun loadPermissions() {
        loadJob = loadJob.ifIsActive {
            launchReport(
                action = PermissionsOperationNames.LOAD_PERMISSIONS,
                onError = { error -> setState { copy(permissions = error.toFailed()) } },
            ) {
                setState { copy(permissions = Loadable.Loading) }
                val permissions = repository.getPermissions()
                setState {
                    copy(
                        permissions = if (permissions.isEmpty()) {
                            Loadable.Empty()
                        } else {
                            Loadable.Ready(value = permissions.toImmutableList())
                        },
                    )
                }
            }
        }
    }
}
