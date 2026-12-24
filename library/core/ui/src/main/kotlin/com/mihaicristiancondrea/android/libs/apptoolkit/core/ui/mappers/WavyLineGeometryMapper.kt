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

import androidx.compose.ui.graphics.Path
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.WavyDividerConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dividers.WavyLineGeometry
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Fits the wave of `il_wavy_line` to a line [length] long and [breadth] across.
 *
 * In the drawable's 8-unit tall viewport a half-wave is 15.2 units long, its control points sit
 * 4.67 units off the centre line, and the stroke is 1 unit wide. A cubic curve peaks at three
 * quarters of its control offset, so the crest reaches 3.5 units, and with half the stroke on top
 * it just touches the edge of the band. The same rule is kept here for any stroke: the crest plus
 * half the stroke fills half the breadth. The square caps reach half a stroke past each end, so
 * the line is inset by that much to stay inside its bounds.
 */
internal fun wavyLineGeometry(length: Float, breadth: Float, strokeWidth: Float): WavyLineGeometry {
    val halfStroke: Float = strokeWidth / 2f
    val drawnLength: Float = max(length - strokeWidth, 0f)
    val naturalHalfWaveLength: Float = breadth * WavyDividerConstants.HALF_WAVE_LENGTH_PER_BREADTH
    val halfWaveCount: Int = if (naturalHalfWaveLength > 0f) {
        max((drawnLength / naturalHalfWaveLength).roundToInt(), 1)
    } else {
        1
    }
    val crest: Float = max(breadth / 2f - halfStroke, 0f)

    return WavyLineGeometry(
        start = halfStroke,
        centre = breadth / 2f,
        halfWaveCount = halfWaveCount,
        halfWaveLength = drawnLength / halfWaveCount,
        controlOffset = crest / WavyDividerConstants.CUBIC_PEAK_PER_CONTROL_OFFSET,
    )
}

/** Traces [WavyLineGeometry] as a path, along x, or along y when [vertical]. */
internal fun WavyLineGeometry.toPath(vertical: Boolean): Path {
    fun point(along: Float, across: Float): Pair<Float, Float> =
        if (vertical) across to along else along to across

    val path = Path()
    val (startX, startY) = point(along = start, across = centre)
    path.moveTo(startX, startY)

    var along: Float = start
    repeat(halfWaveCount) { index ->
        val side: Float = if (index % 2 == 0) -1f else 1f
        val across: Float = centre + side * controlOffset
        val (firstX, firstY) = point(along = along + halfWaveLength / 3f, across = across)
        val (secondX, secondY) = point(along = along + halfWaveLength * 2f / 3f, across = across)
        along += halfWaveLength
        val (endX, endY) = point(along = along, across = centre)
        path.cubicTo(firstX, firstY, secondX, secondY, endX, endY)
    }
    return path
}
