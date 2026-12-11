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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.constants

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/**
 * Persisted preference keys for shell developer overrides.
 *
 * The key names are persisted: renaming one forgets that choice on update.
 */
internal object ShellPreferenceKeys {
    val layoutMode = stringPreferencesKey(name = "layout_mode")
    val topBarOverride = stringPreferencesKey(name = "top_bar_override")
    val tabTransition = stringPreferencesKey(name = "tab_transition")
    val accessoryMode = stringPreferencesKey(name = "accessory_mode")
    val hideBottomBarOnScroll = booleanPreferencesKey(name = "hide_bottom_bar_on_scroll")
    val limitContentWidth = booleanPreferencesKey(name = "limit_content_width")
    val animationSpeed = stringPreferencesKey(name = "animation_speed")
    val backEdgeStyle = stringPreferencesKey(name = "back_edge_style")
    val startOverride = intPreferencesKey(name = "start_override")
    val navigationBarStyle = stringPreferencesKey(name = "navigation_bar_style")
    val navigationTint = stringPreferencesKey(name = "navigation_tint")
    val hideTopBarOnScroll = booleanPreferencesKey(name = "hide_top_bar_on_scroll")
    val entranceStyle = stringPreferencesKey(name = "entrance_style")
    val motionTempo = stringPreferencesKey(name = "motion_tempo")
    val entranceReplay = stringPreferencesKey(name = "entrance_replay")
}
