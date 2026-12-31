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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.developer.ui.states

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceAnimation
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings

/**
 * UI state for the developer options screen.
 *
 * @property settings Current shell settings read from the host repository, starting from its last
 * known snapshot or declared defaults.
 * @property ownEntrance The entrance animation the app draws itself, offered beside the Toolkit's, or
 * null when its default is one of those.
 */
@Immutable
data class DeveloperOptionsUiState(
    val settings: ShellSettings = ShellSettings(),
    val ownEntrance: EntranceAnimation? = null,
)
