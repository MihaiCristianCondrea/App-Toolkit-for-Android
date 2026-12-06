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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.states

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.models.SettingsSearchResult

/**
 * What the settings list renders.
 *
 * @property catalog The host's root settings. Empty, with a message, when they list no row.
 * @property query The search query, kept across process death.
 * @property results The rows the search found, or null while there is no query or nothing to
 *   search yet.
 */
@Immutable
data class SettingsUiState(
    val catalog: Loadable<SettingsCatalog> = Loadable.Loading,
    val query: String = "",
    val results: List<SettingsSearchResult>? = null,
)
