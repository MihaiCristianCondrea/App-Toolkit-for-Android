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

/** Storage and platform setting constants used to track Quick Settings tile membership. */
internal object QuickSettingsConstants {
    const val PREFERENCES_NAME: String = "quick_settings_tiles"
    const val SYSUI_QS_TILES_SETTING: String = "sysui_qs_tiles"
    const val CUSTOM_TILE_PREFIX: String = "custom("
    const val CUSTOM_TILE_SUFFIX: String = ")"
}
