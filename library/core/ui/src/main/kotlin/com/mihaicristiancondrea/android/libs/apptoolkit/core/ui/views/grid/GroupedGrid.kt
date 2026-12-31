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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.grid

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.DimensionConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.cornerShape
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.groupedGridRows
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.grid.GroupedGridItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.grid.GroupedGridRow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.GroupedGridColors
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.GroupedGridDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.GroupedGridMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.tallestCellHeight
import kotlinx.collections.immutable.ImmutableList

/**
 * A block of category cells laid out as one rounded group.
 *
 * The group is the unit, not the cell: only the corners at the outside of the block are rounded at
 * [outerRadius], every corner where two cells meet is cut at [innerRadius], and the cells are
 * separated by [itemSpacing] rather than floating as separate cards. It is the layout a storage
 * breakdown or a media summary is read in: a badge, what the row is, and how big it is. It works
 * just as well for a block of actions, where a cell has no subtitle.
 *
 * What a caller chooses:
 * - [measurements] sets the height of a cell and everything that scales with it, the way a size
 *   class does for a button.
 * - [outerRadius] and [innerRadius] set how hard the group and its seams are cut.
 * - [iconShape] cuts the icon badge, and a [GroupedGridItem] may override it per cell. Any [Shape]
 *   works, so `MaterialShapes.Cookie9Sided.toShape()` and the rest of the Material 3 shape set are
 *   available without the toolkit shipping artwork of its own.
 * - [columns] sets how many cells share a row. A last row that is short shares its width between
 *   the cells it does have, so a lone leftover item spans the row.
 *
 * @param items Cells to render, in order. An empty list renders nothing.
 * @param bounceOnClick `true` scales a cell down while it is held. Off by default: a grid is read as
 * one block, and a cell that shrinks on its own breaks the block apart.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GroupedGrid(
    items: ImmutableList<GroupedGridItem>,
    modifier: Modifier = Modifier,
    columns: Int = 2,
    measurements: GroupedGridMeasurements = GroupedGridMeasurements.Medium,
    outerRadius: Dp = 20.dp,
    innerRadius: Dp = 2.dp,
    itemSpacing: Dp = DimensionConstants.Level2,
    iconShape: Shape = MaterialShapes.Circle.toShape(),
    colors: GroupedGridColors = GroupedGridDefaults.colors(),
    bounceOnClick: Boolean = false,
) {
    if (items.isEmpty()) return

    val rows: ImmutableList<GroupedGridRow> = remember(items.size, columns) {
        groupedGridRows(itemCount = items.size, columns = columns)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
    ) {
        rows.forEachIndexed { rowIndex, row ->
            key(row.key) {
                if (rowIndex > 0) {
                    Spacer(modifier = Modifier.height(height = itemSpacing))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tallestCellHeight(cells = row.cells.size),
                    horizontalArrangement = Arrangement.spacedBy(space = itemSpacing),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.cells.forEach { cell ->
                        val shape: Shape = cell.corners.cornerShape(
                            outerRadius = outerRadius,
                            innerRadius = innerRadius,
                        )

                        GroupedGridCard(
                            item = items[cell.itemIndex],
                            shape = shape,
                            measurements = measurements,
                            iconShape = iconShape,
                            colors = colors,
                            bounceOnClick = bounceOnClick,
                        )
                    }
                }
            }
        }
    }
}
