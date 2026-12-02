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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.mappers

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.domain.models.ThemeMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.constants.ThemeModePreferenceValues

/** Decodes a stored theme mode, falling back to the system when the value is absent or unknown. */
internal fun String?.toThemeMode(): ThemeMode = when (this) {
    ThemeModePreferenceValues.LIGHT -> ThemeMode.LIGHT
    ThemeModePreferenceValues.DARK -> ThemeMode.DARK
    else -> ThemeMode.FOLLOW_SYSTEM
}

/** Encodes the selected theme mode using the existing preference values. */
internal fun ThemeMode.toPreferenceValue(): String = when (this) {
    ThemeMode.FOLLOW_SYSTEM -> ThemeModePreferenceValues.FOLLOW_SYSTEM
    ThemeMode.LIGHT -> ThemeModePreferenceValues.LIGHT
    ThemeMode.DARK -> ThemeModePreferenceValues.DARK
}
