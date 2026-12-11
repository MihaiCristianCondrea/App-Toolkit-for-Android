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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.mappers

import androidx.compose.ui.unit.DpSize
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.constants.AppIconsWidgetDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetLayoutSpec

/**
 * Resolves column count, label visibility, and tile geometry from the launcher's exact widget size.
 */
internal fun DpSize.toAppIconsWidgetLayoutSpec(): AppIconsWidgetLayoutSpec {
    val columns = when {
        width < AppIconsWidgetDefaults.THREE_COLUMNS_MIN_WIDTH -> AppIconsWidgetDefaults.TWO_COLUMNS
        width < AppIconsWidgetDefaults.FOUR_COLUMNS_MIN_WIDTH -> AppIconsWidgetDefaults.THREE_COLUMNS
        width < AppIconsWidgetDefaults.FIVE_COLUMNS_MIN_WIDTH -> AppIconsWidgetDefaults.FOUR_COLUMNS
        else -> AppIconsWidgetDefaults.FIVE_COLUMNS
    }
    val showAppNames = width >= AppIconsWidgetDefaults.APP_NAMES_MIN_WIDTH &&
        height >= AppIconsWidgetDefaults.APP_NAMES_MIN_HEIGHT
    val isCompactHeight = height < AppIconsWidgetDefaults.COMPACT_HEIGHT_THRESHOLD
    val isCompactWideRow = !showAppNames && columns >= AppIconsWidgetDefaults.FOUR_COLUMNS
    val horizontalPadding = if (columns == AppIconsWidgetDefaults.TWO_COLUMNS) {
        AppIconsWidgetDefaults.COMPACT_HORIZONTAL_PADDING
    } else {
        AppIconsWidgetDefaults.SCAFFOLD_HORIZONTAL_PADDING
    }
    val cellHalfSpacing = if (isCompactWideRow) {
        AppIconsWidgetDefaults.COMPACT_CELL_HALF_SPACING
    } else {
        AppIconsWidgetDefaults.CELL_HALF_SPACING
    }
    val tileHorizontalPadding = if (showAppNames) {
        AppIconsWidgetDefaults.LABELED_TILE_HORIZONTAL_PADDING
    } else {
        cellHalfSpacing
    }
    val availableIconWidth =
        ((width - horizontalPadding * 2) / columns) - (cellHalfSpacing * 2) - (tileHorizontalPadding * 2)

    val preferredIconSize = when {
        isCompactWideRow -> AppIconsWidgetDefaults.ICON_SIZE_COMPACT
        showAppNames && columns < AppIconsWidgetDefaults.FIVE_COLUMNS -> AppIconsWidgetDefaults.ICON_SIZE_EXPANDED
        else -> AppIconsWidgetDefaults.ICON_SIZE_STANDARD
    }
    val iconSize = when {
        availableIconWidth < AppIconsWidgetDefaults.ICON_SIZE_STANDARD -> AppIconsWidgetDefaults.ICON_SIZE_COMPACT
        availableIconWidth < preferredIconSize -> AppIconsWidgetDefaults.ICON_SIZE_STANDARD
        else -> preferredIconSize
    }
    val iconCornerRadius = if (iconSize <= AppIconsWidgetDefaults.ICON_SIZE_COMPACT) {
        AppIconsWidgetDefaults.ICON_CORNER_RADIUS_COMPACT
    } else {
        AppIconsWidgetDefaults.ICON_CORNER_RADIUS_STANDARD
    }

    return AppIconsWidgetLayoutSpec(
        columns = columns,
        showAppNames = showAppNames,
        showHeaderTitle = width >= AppIconsWidgetDefaults.HEADER_TITLE_MIN_WIDTH,
        showStateIcon = height >= AppIconsWidgetDefaults.STATE_ICON_MIN_HEIGHT,
        showStateMessage = height >= AppIconsWidgetDefaults.STATE_MESSAGE_MIN_HEIGHT,
        horizontalPadding = horizontalPadding,
        bottomPadding = if (isCompactHeight) {
            AppIconsWidgetDefaults.COMPACT_BOTTOM_PADDING
        } else {
            AppIconsWidgetDefaults.CONTENT_BOTTOM_PADDING
        },
        cellHalfSpacing = cellHalfSpacing,
        tileCornerRadius = if (isCompactWideRow) {
            AppIconsWidgetDefaults.COMPACT_TILE_CORNER_RADIUS
        } else {
            AppIconsWidgetDefaults.TILE_CORNER_RADIUS
        },
        iconOnlyTileHeight = if (isCompactWideRow) {
            AppIconsWidgetDefaults.COMPACT_ICON_ONLY_TILE_HEIGHT
        } else {
            AppIconsWidgetDefaults.ICON_ONLY_TILE_HEIGHT
        },
        iconSize = iconSize,
        iconCornerRadius = iconCornerRadius,
    )
}
