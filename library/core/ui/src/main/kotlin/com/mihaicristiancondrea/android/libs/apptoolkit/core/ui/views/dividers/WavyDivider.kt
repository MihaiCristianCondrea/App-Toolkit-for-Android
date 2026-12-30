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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dividers

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DividerDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toPath
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.wavyLineGeometry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.WavyLineGeometry

/**
 * A horizontal divider drawn as the toolkit's wavy line, `il_wavy_line`.
 *
 * It fills the available width and adapts to whatever it is given. The wave scales with
 * [waveHeight], keeping the drawable's proportions, and its wavelength is stretched or squeezed
 * slightly so a whole number of half-waves fits the width. Both ends therefore end on
 * the centre line at any width, instead of the wave being cut off mid-curve.
 *
 * Like Material's `HorizontalDivider` it is decorative and adds nothing to the semantics tree.
 *
 * @param modifier applied to the divider. Constrain its width here to shorten it.
 * @param waveHeight the band the wave occupies, crest to trough including the stroke. The wave is
 * longer when this is taller, so the curve keeps its shape.
 * @param thickness the stroke width of the line.
 * @param color the line colour. Defaults to the colour of Material's plain dividers.
 */
@Composable
fun HorizontalWavyDivider(
    modifier: Modifier = Modifier,
    waveHeight: Dp = 8.dp,
    thickness: Dp = 1.dp,
    color: Color = DividerDefaults.color,
) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(waveHeight)
            .drawWavyLine(vertical = false, thickness = thickness, color = color),
    )
}

/**
 * A vertical divider drawn as the toolkit's wavy line, running top to bottom.
 *
 * It fills the available height and adapts to it the same way [HorizontalWavyDivider] adapts to
 * its width. Give it a bounded height, for example inside a `Row` with
 * `Modifier.height(IntrinsicSize.Min)`, since an unbounded one has nothing to fill.
 *
 * @param modifier applied to the divider. Constrain its height here to shorten it.
 * @param waveWidth the band the wave occupies, side to side including the stroke.
 * @param thickness the stroke width of the line.
 * @param color the line colour. Defaults to the colour of Material's plain dividers.
 */
@Composable
fun VerticalWavyDivider(
    modifier: Modifier = Modifier,
    waveWidth: Dp = 8.dp,
    thickness: Dp = 1.dp,
    color: Color = DividerDefaults.color,
) {
    Spacer(
        modifier = modifier
            .fillMaxHeight()
            .width(waveWidth)
            .drawWavyLine(vertical = true, thickness = thickness, color = color),
    )
}

/**
 * Builds the wave once per size and redraws it from that cache.
 *
 * The path only depends on the size and the stroke width, so neither scrolling nor a colour change
 * rebuilds it.
 */
private fun Modifier.drawWavyLine(vertical: Boolean, thickness: Dp, color: Color): Modifier =
    drawWithCache {
        val strokeWidth: Float = thickness.toPx()
        val geometry: WavyLineGeometry = wavyLineGeometry(
            length = if (vertical) size.height else size.width,
            breadth = if (vertical) size.width else size.height,
            strokeWidth = strokeWidth,
        )
        val path: Path = geometry.toPath(vertical = vertical)
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Square)
        onDrawBehind {
            drawPath(path = path, color = color, style = stroke)
        }
    }
