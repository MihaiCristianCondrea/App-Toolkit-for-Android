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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.contracts

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchEnvironment

/** What the settings list asks its ViewModel to do. */
sealed interface SettingsEvent {
    /** Loads the host's settings, each time the list is shown and on retry. */
    data object Load : SettingsEvent

    /** Searches the settings for [query]; a blank query shows the categories again. */
    data class SetQuery(val query: String) : SettingsEvent

    /**
     * The screen's graph, capabilities or resources changed, such as after a locale change, so
     * the search rebuilds its rows from [environment] on the next search.
     */
    data class SetSearchEnvironment(val environment: SettingsSearchEnvironment) : SettingsEvent
}
