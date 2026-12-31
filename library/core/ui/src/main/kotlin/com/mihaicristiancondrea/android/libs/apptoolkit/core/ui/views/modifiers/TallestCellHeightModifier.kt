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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout

/**
 * Gives a row of equally weighted cells the height of its tallest cell, so all its cards can fill it.
 *
 * `height(IntrinsicSize.Min)` asks for that height at each cell's width rounded up. When the pixels
 * don't divide evenly, the row then lays some cells out one pixel narrower. A text that wraps onto one
 * more line because of that pixel has no room, and what is below it gets cut. Here the height is asked
 * for at the narrowest width a cell can get.
 *
 * @param cells How many cells share the row's width.
 */
fun Modifier.tallestCellHeight(cells: Int): Modifier = layout { measurable, constraints ->
    val width = if (constraints.hasBoundedWidth) constraints.maxWidth - cells else constraints.maxWidth
    val height = measurable.minIntrinsicHeight(width.coerceAtLeast(0)).coerceIn(constraints.minHeight, constraints.maxHeight)
    val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
    layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
}
