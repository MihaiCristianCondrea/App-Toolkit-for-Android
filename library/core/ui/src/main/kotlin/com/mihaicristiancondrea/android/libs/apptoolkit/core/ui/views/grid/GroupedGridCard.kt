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
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.IconFromSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.buttons.ButtonFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.grid.GroupedGridItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.GroupedGridColors
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.GroupedGridMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.cellHeight
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.iconContainerSize
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.iconSize
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.iconSpacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.subtitleTextStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.grid.titleTextStyle

/** One cell of the group: the icon badge, the title, and the optional supporting line. */
@Composable
internal fun RowScope.GroupedGridCard(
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
