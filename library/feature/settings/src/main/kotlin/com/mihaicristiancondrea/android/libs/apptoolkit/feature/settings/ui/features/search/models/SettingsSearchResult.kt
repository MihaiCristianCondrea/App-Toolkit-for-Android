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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models

import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey

/** One row the settings search found. */
@Immutable
sealed interface SettingsSearchResult {

    /** Identifies the result in the list. */
    val key: String

    /**
     * A root settings row, drawn as the settings screen draws it.
     *
     * @property destination The row's page, or null when the graph does not register it and only
     *   the row's action is left to handle the click.
     */
    data class Root(
        override val key: String,
        val destination: NavKey?,
    ) : SettingsSearchResult

    /**
     * A row on one of the settings pages.
     *
     * @property section The page it lives on, shown under the title.
     */
    data class Page(
        override val key: String,
        val title: String,
        val section: String,
        val destination: NavKey,
    ) : SettingsSearchResult
}
