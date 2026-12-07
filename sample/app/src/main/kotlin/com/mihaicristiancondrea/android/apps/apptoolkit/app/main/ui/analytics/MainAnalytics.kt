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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.analytics

import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.MeasureScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.PlayScreen
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys.QuickToolsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen

/** The main activity's screen, the one its ViewModel reports operations under. */
val MAIN_SCREEN: TrackedScreen = TrackedScreen(name = "Main", className = "MainScreen")

/** The `start_workspace` user property: the workspace the app opens on. */
const val START_WORKSPACE_USER_PROPERTY: String = "start_workspace"

/**
 * The `start_workspace` value of the tab [key] the app opens on: `quick_tools`, `measure` or
 * `play`, the names `tool_used` gives the workspaces. Null for anything else, such as the start
 * screens before onboarding, which say nothing about a choice.
 */
fun startWorkspaceOf(key: NavKey): String? = when (key) {
    QuickToolsScreen -> "quick_tools"
    MeasureScreen -> "measure"
    PlayScreen -> "play"
    else -> null
}
