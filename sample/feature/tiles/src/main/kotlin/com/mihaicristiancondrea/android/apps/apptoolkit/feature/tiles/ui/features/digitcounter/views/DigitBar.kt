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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.views

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

/**
 * A round bar that grows from the bottom to [share] of the height it is given. The smallest bar is a
 * dot, so a digit that is there once still shows next to one that is there a hundred times.
 *
 * @param visible Whether there is a bar at all.
 */
@Composable
internal fun DigitBar(
    share: Float,
    visible: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val dot = animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "digit-bar-dot",
    )
    val length = animateFloatAsState(
        targetValue = share,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "digit-bar-length",
    )
    Canvas(modifier = modifier) {
        val height = (size.width * dot.value + (size.height - size.width) * length.value)
            .coerceIn(minimumValue = 0f, maximumValue = size.height)
        drawRoundRect(
            color = color,
            topLeft = Offset(x = 0f, y = size.height - height),
            size = Size(width = size.width, height = height),
            cornerRadius = CornerRadius(x = size.width / 2f),
        )
    }
}
