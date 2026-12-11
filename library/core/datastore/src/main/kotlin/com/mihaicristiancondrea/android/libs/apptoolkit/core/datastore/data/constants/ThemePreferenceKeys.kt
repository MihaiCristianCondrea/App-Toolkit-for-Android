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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.constants

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/** Appearance keys shared by theme and seasonal preference transactions. */
internal object ThemePreferenceKeys {
    val themeMode = stringPreferencesKey(name = "theme_mode")
    val amoledMode = booleanPreferencesKey(name = "amoled_mode")
    val dynamicColors = booleanPreferencesKey(name = "dynamic_colors")
    val dynamicPaletteVariant = intPreferencesKey(name = "data_store_dynamic_palette_variant")
    val staticPaletteId = stringPreferencesKey(name = "data_store_static_palette_id")
}
