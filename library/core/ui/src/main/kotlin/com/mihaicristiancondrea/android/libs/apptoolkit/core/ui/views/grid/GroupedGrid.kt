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

import android.view.View
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.DimensionConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.IconFromSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.ButtonFeedback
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
                        .height(IntrinsicSize.Min),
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

/** One cell of the group: the icon badge, the title, and the optional supporting line. */
@Composable
private fun RowScope.GroupedGridCard(
    item: GroupedGridItem,
    shape: Shape,
    measurements: GroupedGridMeasurements,
    iconShape: Shape,
    colors: GroupedGridColors,
    bounceOnClick: Boolean,
) {
    val view: View = LocalView.current
    val hapticFeedback: HapticFeedback = LocalHapticFeedback.current
    val feedback: ButtonFeedback = remember { ButtonFeedback() }

    Card(
        modifier = Modifier
            .weight(weight = 1f)
            .fillMaxHeight()
            .bounceClick(animationEnabled = bounceOnClick && item.enabled),
        onClick = {
            feedback.performClick(view = view, hapticFeedback = hapticFeedback)
            item.onClick()
        },
        enabled = item.enabled,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = colors.containerColor,
            contentColor = colors.contentColor,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .heightIn(min = measurements.cellHeight)
                .padding(paddingValues = measurements.contentPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(size = measurements.iconContainerSize)
                    .clip(shape = item.iconShape ?: iconShape)
                    .background(
                        color = if (item.iconContainerColor.isSpecified) {
                            item.iconContainerColor
                        } else {
                            colors.iconContainerColor
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                IconFromSource(
                    icon = item.icon,
                    contentDescription = null,
                    modifier = Modifier.size(size = measurements.iconSize),
                    tint = if (item.iconContentColor.isSpecified) {
                        item.iconContentColor
                    } else {
                        colors.iconContentColor
                    },
                )
            }

            Spacer(modifier = Modifier.width(width = measurements.iconSpacing))

            Column(modifier = Modifier.weight(weight = 1f)) {
                Text(
                    text = item.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .basicMarquee(),
                    style = measurements.titleTextStyle(),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                item.subtitle?.let { subtitle ->
                    Text(
                        text = subtitle,
                        style = measurements.subtitleTextStyle(),
                        color = colors.subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
