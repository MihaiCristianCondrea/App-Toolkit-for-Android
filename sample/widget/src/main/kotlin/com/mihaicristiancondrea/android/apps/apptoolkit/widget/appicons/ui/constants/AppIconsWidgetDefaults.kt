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

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.longPreferencesKey

/**
 * Breakpoints, geometry tokens, and per-instance preference keys for the App Icons widget.
 */
internal object AppIconsWidgetDefaults {

    // Adaptive width thresholds in dp.
    val THREE_COLUMNS_MIN_WIDTH: Dp = 205.dp
    val FOUR_COLUMNS_MIN_WIDTH: Dp = 280.dp
    val FIVE_COLUMNS_MIN_WIDTH: Dp = 380.dp

    // Adaptive visibility thresholds in dp.
    val HEADER_TITLE_MIN_WIDTH: Dp = 170.dp
    val APP_NAMES_MIN_WIDTH: Dp = 205.dp
    val APP_NAMES_MIN_HEIGHT: Dp = 205.dp
    val STATE_ICON_MIN_HEIGHT: Dp = 195.dp
    val STATE_MESSAGE_MIN_HEIGHT: Dp = 150.dp
    val COMPACT_HEIGHT_THRESHOLD: Dp = 165.dp

    // Glance GridCells.Fixed supports 1..5 columns.
    const val TWO_COLUMNS: Int = 2
    const val THREE_COLUMNS: Int = 3
    const val FOUR_COLUMNS: Int = 4
    const val FIVE_COLUMNS: Int = 5

    // Reference sizes used in tests and responsive sizing checks.
    val SIZE_2X2: DpSize = DpSize(width = 140.dp, height = 140.dp)
    val SIZE_3X2: DpSize = DpSize(width = 220.dp, height = 140.dp)
    val SIZE_3X3: DpSize = DpSize(width = 220.dp, height = 220.dp)
    val SIZE_4X2: DpSize = DpSize(width = 300.dp, height = 140.dp)
    val SIZE_4X4: DpSize = DpSize(width = 300.dp, height = 300.dp)
    val SIZE_5X4: DpSize = DpSize(width = 390.dp, height = 300.dp)

    // Container and header dimensions.
    val SCAFFOLD_HORIZONTAL_PADDING: Dp = 10.dp
    val COMPACT_HORIZONTAL_PADDING: Dp = 8.dp
    val CONTENT_BOTTOM_PADDING: Dp = 10.dp
    val COMPACT_BOTTOM_PADDING: Dp = 8.dp
    val GRID_CONTAINER_CORNER_RADIUS: Dp = 16.dp
    val HEADER_HEIGHT: Dp = 48.dp
    val HEADER_ICON_SIZE: Dp = 22.dp
    val HEADER_ACTION_CORNER_RADIUS: Dp = 24.dp
    val HEADER_TITLE_FONT_SIZE: TextUnit = 15.sp

    // Tile and icon dimensions.
    val CELL_HALF_SPACING: Dp = 4.dp
    val COMPACT_CELL_HALF_SPACING: Dp = 3.dp
    val TILE_CORNER_RADIUS: Dp = 16.dp
    val COMPACT_TILE_CORNER_RADIUS: Dp = 14.dp
    val ICON_ONLY_TILE_HEIGHT: Dp = 56.dp
    val COMPACT_ICON_ONLY_TILE_HEIGHT: Dp = 52.dp
    val LABELED_TILE_VERTICAL_PADDING: Dp = 8.dp
    val LABELED_TILE_HORIZONTAL_PADDING: Dp = 6.dp
    val ICON_SIZE_COMPACT: Dp = 36.dp
    val ICON_SIZE_STANDARD: Dp = 40.dp
    val ICON_SIZE_EXPANDED: Dp = 44.dp
    val ICON_CORNER_RADIUS_COMPACT: Dp = 10.dp
    val ICON_CORNER_RADIUS_STANDARD: Dp = 12.dp
    val LABEL_TOP_SPACING: Dp = 6.dp
    val LABEL_FONT_SIZE: TextUnit = 11.sp

    // Installed badge geometry.
    val INSTALLED_BADGE_SIZE: Dp = 16.dp
    val INSTALLED_BADGE_CORNER_RADIUS: Dp = 8.dp
    val INSTALLED_BADGE_ICON_SIZE: Dp = 10.dp

    // State card spacing.
    val STATE_CARD_PADDING: Dp = 12.dp
    val STATE_ICON_SIZE: Dp = 28.dp
    val STATE_ITEM_SPACING: Dp = 8.dp
    val STATE_MESSAGE_FONT_SIZE: TextUnit = 13.sp

    // Per-instance Glance DataStore preference keys and freshness window.
    val KEY_REFRESH_TOKEN = longPreferencesKey("app_icons_refresh_token")
    val KEY_LAST_FETCHED_TOKEN = longPreferencesKey("app_icons_last_fetched_token")
    val KEY_LAST_FETCH_AT_MS = longPreferencesKey("app_icons_last_fetch_at_ms")
    const val AUTO_REFRESH_INTERVAL_MS: Long = 15L * 60L * 1000L
}
