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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

/**
 * Shapes and colors for Toolkit preference rows built on Material 3 [SegmentedListItem].
 */
object PreferenceItemDefaults {

    /**
     * Shapes for the row at [index] in a group of [count] rows, cut from the theme's shape tokens:
     * [outerShape] rounds the outside of the group and [innerShape] the seams between rows. Unlike
     * `ListItemDefaults.segmentedShapes`, which always rounds the outside with `shapes.large`, the
     * outer shape is chosen per group. A selected or checked row takes [outerShape] on every corner,
     * as Material's segmented lists do; the other interaction states keep the resting shape.
     *
     * Pass `.shape` of the result to a `Card` or `Surface` that sits in the same group.
     */
    @Composable
    fun segmentedShapes(
        index: Int,
        count: Int,
        outerShape: CornerBasedShape = MaterialTheme.shapes.largeIncreased,
        innerShape: CornerBasedShape = MaterialTheme.shapes.extraSmall,
    ): ListItemShapes {
        val isFirst = index == 0
        val isLast = index >= count - 1
        val shape = remember(isFirst, isLast, outerShape, innerShape) {
            innerShape.copy(
                topStart = if (isFirst) outerShape.topStart else innerShape.topStart,
                topEnd = if (isFirst) outerShape.topEnd else innerShape.topEnd,
                bottomStart = if (isLast) outerShape.bottomStart else innerShape.bottomStart,
                bottomEnd = if (isLast) outerShape.bottomEnd else innerShape.bottomEnd,
            )
        }
        return ListItemDefaults.shapes(
            shape = shape,
            selectedShape = outerShape,
            pressedShape = shape,
            focusedShape = shape,
            hoveredShape = shape,
            draggedShape = shape,
        )
    }

    /**
     * Shapes for a row inside a `PreferenceSection`, wherever it stands: the section rounds the outside
     * of the group, so every corner of the row is a seam.
     */
    @Composable
    fun sectionShapes(): ListItemShapes = segmentedShapes(index = 1, count = 3)

    /**
     * Segmented list item colors whose resting surface matches Material 3 filled cards so grouped
     * rows stand out from a plain [MaterialTheme.colorScheme] surface. Icons, summaries and
     * trailing content use [contentColor], and a selected or checked row keeps the resting colors;
     * its control shows the state.
     */
    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
        disabledContainerColor: Color = containerColor,
    ): ListItemColors = ListItemDefaults.segmentedColors(
        containerColor = containerColor,
        contentColor = contentColor,
        leadingContentColor = contentColor,
        trailingContentColor = contentColor,
        supportingContentColor = contentColor,
        disabledContainerColor = disabledContainerColor,
        selectedContainerColor = containerColor,
        selectedContentColor = contentColor,
        selectedLeadingContentColor = contentColor,
        selectedTrailingContentColor = contentColor,
        selectedSupportingContentColor = contentColor,
    )
}
