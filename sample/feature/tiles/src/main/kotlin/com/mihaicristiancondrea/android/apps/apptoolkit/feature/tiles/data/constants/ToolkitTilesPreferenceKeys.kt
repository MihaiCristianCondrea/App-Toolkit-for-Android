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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey

/** Preference keys of the tools. */
internal object ToolkitTilesPreferenceKeys {
    val EXPANDED_CATEGORY_IDS = stringSetPreferencesKey("expanded_toolkit_tile_category_ids")
    val RULER_SCALE = floatPreferencesKey("toolkit_ruler_scale")
    val RULER_UNITS = stringPreferencesKey("toolkit_ruler_units")
    val RULER_EDGE = stringPreferencesKey("toolkit_ruler_edge")
    val RULER_COUNT_FROM_END = booleanPreferencesKey("toolkit_ruler_count_from_end")
    val RULER_INCH_DIVISIONS = intPreferencesKey("toolkit_ruler_inch_divisions")
    val RULER_SYNCED = booleanPreferencesKey("toolkit_ruler_synced")
    val RULER_ADVANCED = booleanPreferencesKey("toolkit_ruler_advanced")
    val COUNTER_VALUE = intPreferencesKey("toolkit_tile_counter_value")
}
