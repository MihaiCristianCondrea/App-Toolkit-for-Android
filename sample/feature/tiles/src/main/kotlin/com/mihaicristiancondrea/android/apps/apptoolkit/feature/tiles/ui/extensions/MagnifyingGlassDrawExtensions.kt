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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.extensions

import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.dp

/**
 * Prepares a magnifying glass of 124 dp and returns what draws it: in the middle, moved sideways by
 * the given pixels, with what [tools] shows there at 1.4 times its size inside.
 */
internal fun CacheDrawScope.magnifyingGlass(
    tools: GraphicsLayer,
    background: Color,
    frame: Color,
): DrawScope.(Float) -> Unit {
    val middle = size.center
    val lens = Path().apply { addOval(Rect(center = middle, radius = 57.dp.toPx())) }
    val handle = Rect(
        offset = middle + Offset(x = 48.dp.toPx(), y = 30.dp.toPx()),
        size = Size(width = 20.dp.toPx(), height = 56.dp.toPx()),
    )
    val neck = CornerRadius(4.dp.toPx())
    val end = CornerRadius(10.dp.toPx())
    val handlePath = Path().apply {
        addRoundRect(RoundRect(rect = handle, topLeft = neck, topRight = neck, bottomRight = end, bottomLeft = end))
    }
    return { look ->
        translate(left = look) {
            rotate(degrees = -45f, pivot = handle.center) { drawPath(path = handlePath, color = frame) }
            clipPath(path = lens) {
                drawCircle(color = background, radius = 57.dp.toPx())
                withTransform({
                    scale(scale = 1.4f, pivot = middle)
                    translate(left = -look)
                }) {
                    drawLayer(tools)
                }
            }
            drawCircle(color = frame, radius = 57.dp.toPx(), style = Stroke(width = 10.dp.toPx()))
        }
    }
}
