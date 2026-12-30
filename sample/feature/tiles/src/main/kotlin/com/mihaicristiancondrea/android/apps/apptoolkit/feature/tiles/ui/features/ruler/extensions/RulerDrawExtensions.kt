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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.extensions

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerGeometry

internal fun DrawScope.drawStrip(edge: RulerEdge, geometry: RulerGeometry, thickness: Float, color: Color) {
    val topLeft = geometry.point(0f, if (edge == RulerEdge.Start) 0f else thickness, edge, size)
    val stripSize = if (geometry.landscape) Size(size.width, thickness) else Size(thickness, size.height)
    val origin = if (geometry.landscape) Offset(0f, topLeft.y) else Offset(topLeft.x, 0f)
    drawRect(color, topLeft = origin, size = stripSize)
}

internal fun DrawScope.drawBand(geometry: RulerGeometry, from: Float, to: Float, color: Color) {
    if (geometry.landscape) {
        drawRect(color, topLeft = Offset(from, 0f), size = Size(to - from, size.height))
    } else {
        drawRect(color, topLeft = Offset(0f, from), size = Size(size.width, to - from))
    }
}

internal fun DrawScope.drawReadingLine(geometry: RulerGeometry, at: Float, color: Color, width: Float) {
    if (geometry.landscape) {
        drawLine(color, Offset(at, 0f), Offset(at, size.height), width)
    } else {
        drawLine(color, Offset(0f, at), Offset(size.width, at), width)
    }
}

/**
 * One scale against [edge]: millimetres with longer ticks at 5 and 10 and a number at each
 * centimetre, or inches split into [inchDivisions] with ticks that shorten with each halving and a
 * number at each inch. The unit's name stands at zero.
 */
internal fun DrawScope.drawScale(
    units: RulerUnits,
    edge: RulerEdge,
    geometry: RulerGeometry,
    pixelsPerMillimetre: Float,
    inchDivisions: Int,
    color: Color,
    labelStyle: TextStyle,
    textMeasurer: TextMeasurer,
) {
    val metric = units == RulerUnits.Metric
    val perMajor = if (metric) 10 else inchDivisions
    val step = if (metric) pixelsPerMillimetre else pixelsPerMillimetre * 25.4f / inchDivisions
    if (step <= 0f) return
    val count = (geometry.length / step).toInt().coerceIn(0, 4000)
    val unitName = if (metric) "cm" else "in"
    for (tick in 0..count) {
        val distance = tick * step
        val at = geometry.along(distance / geometry.length)
        val length: Dp = when {
            tick % perMajor == 0 -> 28.dp
            tick % (perMajor / 2) == 0 -> if (metric) 20.dp else 22.dp
            !metric && perMajor >= 4 && tick % (perMajor / 4) == 0 -> 17.dp
            !metric && perMajor >= 8 && tick % (perMajor / 8) == 0 -> 13.dp
            else -> if (metric) 12.dp else 9.dp
        }
        drawLine(
            color = color,
            start = geometry.point(at, 0f, edge, size),
            end = geometry.point(at, length.toPx(), edge, size),
            strokeWidth = if (tick % perMajor == 0) 1.5.dp.toPx() else 1.dp.toPx(),
        )
        if (tick % perMajor == 0) {
            val label = textMeasurer.measure(if (tick == 0) unitName else (tick / perMajor).toString(), labelStyle)
            val across = length.toPx() + 4.dp.toPx() + (if (geometry.landscape) label.size.height else label.size.width) / 2f
            val centre = geometry.point(at, across, edge, size)
            val maxX = (size.width - label.size.width).coerceAtLeast(0f)
            val maxY = (size.height - label.size.height).coerceAtLeast(0f)
            drawText(
                textLayoutResult = label,
                topLeft = Offset(
                    (centre.x - label.size.width / 2f).coerceIn(0f, maxX),
                    (centre.y - label.size.height / 2f).coerceIn(0f, maxY),
                ),
            )
        }
    }
}
