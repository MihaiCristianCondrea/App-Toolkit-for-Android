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
import androidx.datastore.preferences.core.stringPreferencesKey

/** Stored weather settings, holiday greetings, and snapshots. */
internal object SeasonalPreferenceKeys {
    val unlocked = booleanPreferencesKey(name = "seasonal_themes_unlocked")
    val weatherEffect = stringPreferencesKey(name = "seasonal_weather_effect")
    val lastHolidayGreeting = stringPreferencesKey(name = "seasonal_last_holiday_greeting")
    val holidaySeason = stringPreferencesKey(name = "seasonal_holiday_theme_season")
    val previousPaletteId = stringPreferencesKey(name = "seasonal_holiday_previous_palette_id")
    val previousDynamicColors = booleanPreferencesKey(name = "seasonal_holiday_previous_dynamic_colors")
    /** The theme mode saved before a holiday. Its key predates the `seasonal_` prefix. */
    val previousThemeMode = stringPreferencesKey(name = "holiday_previous_theme_mode")
}
