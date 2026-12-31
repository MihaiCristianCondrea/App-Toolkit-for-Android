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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge

/**
 * Maps between a distance from zero, as a fraction of the ruler's length, and the screen. The ruler runs
 * down the screen in portrait and across it in landscape.
 *
 * @property back Where zero is, from the start of the ruler (0) to its end (1). It is in between only
 * while zero moves from one to the other.
 */
internal class RulerGeometry(val landscape: Boolean, val size: Size, val back: Float) {
    val length: Float = if (landscape) size.width else size.height

    /** The position of zero along the ruler. */
    val zero: Float = length * back

    /** The position along the ruler of a distance from zero given as a fraction of its length. */
    fun along(fraction: Float): Float = zero + (1f - 2f * back) * length * fraction

    /** The distance from zero of a point on screen, as a fraction of the ruler's length. */
    fun fraction(point: Offset): Float {
        val raw = ((if (landscape) point.x else point.y) / length.coerceAtLeast(1f)).coerceIn(0f, 1f)
        return if (back > 0.5f) 1f - raw else raw
    }

    /** The edge whose scale, [reach] wide, a point is on, or null when it is on neither. */
    fun edgeAt(point: Offset, reach: Float): RulerEdge? {
        val cross = if (landscape) point.y else point.x
        val width = if (landscape) size.height else size.width
        return when {
            cross <= reach -> RulerEdge.Start
            cross >= width - reach -> RulerEdge.End
            else -> null
        }
    }

    /** A point at [along] on the ruler and [across] in from [edge]. */
    fun point(along: Float, across: Float, edge: RulerEdge): Offset {
        val cross = if (edge == RulerEdge.Start) across else (if (landscape) size.height else size.width) - across
        return if (landscape) Offset(along, cross) else Offset(cross, along)
    }

    /** The part of the scale on [edge], [reach] wide, between two positions along the ruler. */
    fun part(from: Float, to: Float, reach: Float, edge: RulerEdge): Rect {
        val a = point(minOf(from, to), 0f, edge)
        val b = point(maxOf(from, to), reach, edge)
        return Rect(minOf(a.x, b.x), minOf(a.y, b.y), maxOf(a.x, b.x), maxOf(a.y, b.y))
    }
}
