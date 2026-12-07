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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The Quick Tools tab. The serial name and [ROUTE_ID] keep the tab's earlier name, `ToolkitTilesScreen`,
 * so saved back stacks and startup-page choices still restore.
 */
@Serializable
@SerialName("com.mihaicristiancondrea.android.apps.apptoolkit.app.navigation.ToolkitTilesScreen")
data object QuickToolsScreen : NavKey {
    /** Persisted identifier for this destination, shared by DI qualifiers and the startup-page setting. */
    const val ROUTE_ID: String = "toolkit_tiles"
}
