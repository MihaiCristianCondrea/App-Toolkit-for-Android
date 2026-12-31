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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.grid.GroupedGridCell
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.grid.GroupedGridCorners
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.grid.GroupedGridRow
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/**
 * Plans the rows of a grid, and which corners of which cells are cut at the group's outer radius.
 *
 * The rules the grid is drawn by live here rather than in the composable so they can be read and
 * tested without a device:
 * - Items fill rows of [columns] in order. A last row that is short shares its width between the
 *   cells it does have, so a lone leftover item spans the row.
 * - A corner is cut at the outer radius when it is at the outside of the group: the top row's
 *   leading and trailing corners, and the last row's. Every other corner is an inner one. A grid of
 *   one item is its own top and last row, so all four of its corners are outer ones.
 */
internal fun groupedGridRows(
    itemCount: Int,
    columns: Int,
): ImmutableList<GroupedGridRow> {
    if (itemCount <= 0 || columns <= 0) return persistentListOf()

    val itemRows: List<List<Int>> = (0 until itemCount).chunked(size = columns)

    return itemRows.mapIndexed { rowIndex, indices ->
        val isTopRow: Boolean = rowIndex == 0
        val isLastRow: Boolean = rowIndex == itemRows.lastIndex

        GroupedGridRow(
            key = "grouped-grid-row-${indices.first()}",
            cells = indices.mapIndexed { cellIndex, itemIndex ->
                val isStartCell: Boolean = cellIndex == 0
                val isEndCell: Boolean = cellIndex == indices.lastIndex

                GroupedGridCell(
                    itemIndex = itemIndex,
                    corners = GroupedGridCorners(
                        topStart = isTopRow && isStartCell,
                        topEnd = isTopRow && isEndCell,
                        bottomStart = isLastRow && isStartCell,
                        bottomEnd = isLastRow && isEndCell,
                    ),
                )
            }.toImmutableList(),
        )
    }.toImmutableList()
}

/** Resolves the four flags into the shape a cell is clipped with. */
internal fun GroupedGridCorners.cornerShape(outerRadius: Dp, innerRadius: Dp): RoundedCornerShape =
    RoundedCornerShape(
        topStart = if (topStart) outerRadius else innerRadius,
        topEnd = if (topEnd) outerRadius else innerRadius,
        bottomStart = if (bottomStart) outerRadius else innerRadius,
        bottomEnd = if (bottomEnd) outerRadius else innerRadius,
    )
