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
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetLayoutSpec

/**
 * Resolves column count, label visibility, and tile geometry from the launcher's exact widget size.
 */
internal fun DpSize.toAppIconsWidgetLayoutSpec(): AppIconsWidgetLayoutSpec {
    val columns = when {
        width < 205.dp -> 2
        width < 280.dp -> 3
        width < 380.dp -> 4
        else -> 5
    }
    val showAppNames = width >= 205.dp &&
        height >= 205.dp
    val isCompactHeight = height < 165.dp
    val isCompactWideRow = !showAppNames && columns >= 4
    val horizontalPadding = if (columns == 2) {
        8.dp
    } else {
        10.dp
    }
    val cellHalfSpacing = if (isCompactWideRow) {
        3.dp
    } else {
        4.dp
    }
    val tileHorizontalPadding = if (showAppNames) {
        6.dp
    } else {
        cellHalfSpacing
    }
    val availableIconWidth =
        ((width - horizontalPadding * 2) / columns) - (cellHalfSpacing * 2) - (tileHorizontalPadding * 2)

    val preferredIconSize = when {
        isCompactWideRow -> 36.dp
        showAppNames && columns < 5 -> 44.dp
        else -> 40.dp
    }
    val iconSize = when {
        availableIconWidth < 40.dp -> 36.dp
        availableIconWidth < preferredIconSize -> 40.dp
        else -> preferredIconSize
    }
    val iconCornerRadius = if (iconSize <= 36.dp) {
        10.dp
    } else {
        12.dp
    }

    return AppIconsWidgetLayoutSpec(
        columns = columns,
        showAppNames = showAppNames,
        showHeaderTitle = width >= 170.dp,
        showStateIcon = height >= 195.dp,
        showStateMessage = height >= 150.dp,
        horizontalPadding = horizontalPadding,
        bottomPadding = if (isCompactHeight) {
            8.dp
        } else {
            10.dp
        },
        cellHalfSpacing = cellHalfSpacing,
        tileCornerRadius = if (isCompactWideRow) {
            14.dp
        } else {
            16.dp
        },
        iconOnlyTileHeight = if (isCompactWideRow) {
            52.dp
        } else {
            56.dp
        },
        iconSize = iconSize,
        iconCornerRadius = iconCornerRadius,
    )
}
