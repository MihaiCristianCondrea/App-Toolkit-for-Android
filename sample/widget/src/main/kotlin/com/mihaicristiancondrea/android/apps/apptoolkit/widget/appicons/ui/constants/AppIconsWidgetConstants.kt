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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.constants

import androidx.datastore.preferences.core.longPreferencesKey

/** Per-instance preference keys and freshness window of the App Icons widget. */
internal object AppIconsWidgetConstants {
    val KEY_REFRESH_TOKEN = longPreferencesKey("app_icons_refresh_token")
    val KEY_LAST_FETCHED_TOKEN = longPreferencesKey("app_icons_last_fetched_token")
    val KEY_LAST_FETCH_AT_MS = longPreferencesKey("app_icons_last_fetch_at_ms")
    const val AUTO_REFRESH_INTERVAL_MS: Long = 15L * 60L * 1000L
}
