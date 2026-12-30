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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.carousel

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.PageIndicatorConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.transformers.pageIndicatorWindowStart
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sin

/**
 * - The animation position is read while drawing, rather than recomposing the whole component on
 *   every frame.
 * - Inactive dots keep their fixed circular shape.
 * - The fraction determines how far the active dot has travelled towards the next page.
 * - At the midpoint the circle becomes a capsule; at integer page positions it returns to a circle.
 */
@Composable
internal fun PageIndicatorCanvas(
    pageCount: Int,
    selectedIndex: Int,
    positionProvider: () -> Float,
    modifier: Modifier,
    dotSize: Dp,
    dotSpacing: Dp,
    maxVisibleDots: Int,
    selectedColor: Color,
    unselectedColor: Color,
    pageDescription: String?,
) {
    require(dotSize > 0.dp)
    require(dotSpacing >= 0.dp)
    require(maxVisibleDots >= 2)

    val visibleDots = minOf(pageCount, maxVisibleDots)
    val dotStep = dotSize + dotSpacing
    val indicatorWidth = dotSize + dotStep * (visibleDots - 1)
    val indicatorHeight = maxOf(dotSize, 8.dp)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val description = pageDescription
        ?: "Page ${selectedIndex.coerceIn(0, pageCount - 1) + 1} of $pageCount"

    Canvas(
        modifier = modifier
            .semantics {
                stateDescription = description
            }
            .width(indicatorWidth)
            .height(indicatorHeight),
    ) {
        val diameter = dotSize.toPx()
        val radius = diameter / 2f
        val step = dotStep.toPx()
        val centerY = size.height / 2f

        val position = positionProvider()
            .coerceIn(0f, (pageCount - 1).toFloat())

        val windowStart = pageIndicatorWindowStart(
            position = position,
            pageCount = pageCount,
            visibleDots = visibleDots,
        )

        fun centerX(page: Float): Float {
            val logicalX = radius + (page - windowStart) * step
            return if (isRtl) size.width - logicalX else logicalX
        }

        clipRect {
            val firstVisible = floor(windowStart)
                .toInt()
                .coerceAtLeast(0)

            val lastVisible = ceil(windowStart + visibleDots)
                .toInt()
                .coerceAtMost(pageCount - 1)

            for (index in firstVisible..lastVisible) {
                drawCircle(
                    color = unselectedColor,
                    radius = radius,
                    center = Offset(
                        x = centerX(index.toFloat()),
                        y = centerY,
                    ),
                )
            }

            val fraction = position - floor(position)

            val stretch = sin(PI * fraction).toFloat()
            val capsuleWidth = diameter + step * PageIndicatorConstants.CAPSULE_STRETCH * stretch

            val activeCenterX = centerX(position)

            drawRoundRect(
                color = selectedColor,
                topLeft = Offset(
                    x = activeCenterX - capsuleWidth / 2f,
                    y = centerY - radius,
                ),
                size = Size(
                    width = capsuleWidth,
                    height = diameter,
                ),
                cornerRadius = CornerRadius(radius),
            )
        }
    }
}
