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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

/**
 * A straight line that leaves a gap around every one of [labels] it would run through. The gap is an oval
 * around the label, so it opens little by little as the line comes to it.
 */
internal fun DrawScope.drawLineAround(
    labels: List<Rect>,
    color: Color,
    start: Offset,
    end: Offset,
    strokeWidth: Float,
    cap: StrokeCap = StrokeCap.Butt,
    alpha: Float = 1f,
) {
    var from = 0f
    val gaps = labels.mapNotNull { gapAround(it, start, end) }.sortedBy { it.start }
    for (gap in gaps + (1f..1f)) {
        if (gap.start > from) drawLine(color, lerp(start, end, from), lerp(start, end, gap.start), strokeWidth, cap, alpha = alpha)
        from = maxOf(from, gap.endInclusive)
    }
}

/** The part of the line from [start] to [end] inside the oval around [label], as fractions of the line. */
private fun DrawScope.gapAround(label: Rect, start: Offset, end: Offset): ClosedFloatingPointRange<Float>? {
    val radiusX = label.width / 2f + 5.dp.toPx()
    val radiusY = label.height / 2f + 1.dp.toPx()
    val x = (end.x - start.x) / radiusX
    val y = (end.y - start.y) / radiusY
    val fromX = (start.x - label.center.x) / radiusX
    val fromY = (start.y - label.center.y) / radiusY
    val a = x * x + y * y
    val b = fromX * x + fromY * y
    val inside = b * b - a * (fromX * fromX + fromY * fromY - 1f)
    if (a == 0f || inside <= 0f) return null
    val root = sqrt(inside)
    val gap = ((-b - root) / a).coerceAtLeast(0f)..((-b + root) / a).coerceAtMost(1f)
    return gap.takeUnless { it.isEmpty() }
}
