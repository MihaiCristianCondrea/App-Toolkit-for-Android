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

import android.content.res.Resources
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellCapabilitiesUiModel

/**
 * What the settings search reads from the screen that shows it.
 *
 * @property capabilities The app's shell capabilities, which decide the rows some pages show.
 * @property isRegistered Whether the app's graph registers a page; no result opens one it does not.
 * @property resources Resolve the rows' text in the locale the screen draws in.
 */
class SettingsSearchEnvironment(
    val capabilities: ShellCapabilitiesUiModel,
    val isRegistered: (NavKey) -> Boolean,
    val resources: Resources,
)
