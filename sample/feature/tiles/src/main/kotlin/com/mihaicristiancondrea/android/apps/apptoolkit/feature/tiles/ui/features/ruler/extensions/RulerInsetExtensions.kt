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

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerMotion
import kotlin.math.roundToInt

/** Keeps the content between the scales, and makes room as they fold away and come back. */
internal fun Modifier.betweenScales(motion: RulerMotion, landscape: Boolean): Modifier = layout { measurable, constraints ->
    val start = (88.dp.toPx() * motion.strip(RulerEdge.Start).open).roundToInt().coerceAtLeast(0)
    val end = (88.dp.toPx() * motion.strip(RulerEdge.End).open).roundToInt().coerceAtLeast(0)
    val content = measurable.measure(
        if (landscape) constraints.offset(vertical = -start - end) else constraints.offset(horizontal = -start - end),
    )
    val width = if (landscape) content.width else content.width + start + end
    val height = if (landscape) content.height + start + end else content.height
    layout(constraints.constrainWidth(width), constraints.constrainHeight(height)) {
        if (landscape) content.place(0, start) else content.place(start, 0)
    }
}
