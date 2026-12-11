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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models

import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey

/**
 * One root settings row, and a result the settings search can find.
 *
 * @property key Identifies the row: the analytics key, the list item key, and the key the host's
 *   settings screen matches its icons and colors to.
 * @property destination The page the row opens, such as `DisplaySettingsScreen`.
 * @property action Names something the row does outside the app, such as opening the system's
 *   notification settings. The host's settings screen runs it; when it reports that it did not
 *   handle the click, the row opens [destination] instead.
 */
@Immutable
data class SettingsCatalogEntry(
    val key: String,
    val title: SettingsText,
    val summary: SettingsText? = null,
    val destination: NavKey? = null,
    val action: String? = null,
)
