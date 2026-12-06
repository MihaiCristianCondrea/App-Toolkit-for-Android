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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * The places a host app can open on, in the order the startup page dialog lists them.
 *
 * A host binds one in Koin. The display settings page and the settings search offer the startup
 * page row only when it holds more than one destination, and the dialog selects the first one
 * while nothing is stored. The chosen route is kept by `DisplayPreferencesRepository`.
 *
 * @param destinations Each route with its label.
 */
@Immutable
class StartupDestinations(destinations: List<StartupDestination>) {
    /** The routes and labels in picker order. */
    val destinations: ImmutableList<StartupDestination> = destinations.toImmutableList()
}
