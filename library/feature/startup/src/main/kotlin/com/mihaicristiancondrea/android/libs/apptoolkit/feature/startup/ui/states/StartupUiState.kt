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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.states

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Everything the startup screen renders.
 *
 * @property consent Where the consent request stands. The welcome page and its Agree button show
 * once it is [ConsentRequestStatus.Settled].
 * @property permissionRequest Startup permissions the screen should request now, in request
 * order. Empty when there is nothing to request or the request has been made.
 */
@Immutable
data class StartupUiState(
    val consent: ConsentRequestStatus = ConsentRequestStatus.Pending,
    val permissionRequest: ImmutableList<String> = persistentListOf(),
)
