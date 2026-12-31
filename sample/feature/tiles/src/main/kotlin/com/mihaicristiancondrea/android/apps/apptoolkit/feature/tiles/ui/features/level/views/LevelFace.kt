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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.views

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.LevelReading
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toolAccentOf
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults

/**
 * The Quick Tools widget's level: guide lines edge to edge, a target ring and the bubble, in the
 * sensor tools' teal (the marketing kit's `levelDial(..., { ring: false, edge: true })`). The
 * bubble reaches the ring's edge at 10° of tilt, so small tilts read clearly at this size.
 */
@Composable
internal fun LevelFace(reading: LevelReading, modifier: Modifier = Modifier) {
    val colors = ToolCardDefaults.colors(accent = toolAccentOf(toolId = ToolkitTileIds.BUBBLE_LEVEL))
    val side = animateFloatAsState(
        targetValue = reading.side,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "level-face-side",
    )
    val front = animateFloatAsState(
        targetValue = reading.front,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "level-face-front",
    )
    Canvas(modifier) {
        val unit = size.minDimension / 100f
        val guide = colors.accent.copy(alpha = 0.5f)
        drawLine(guide, Offset(0f, center.y), Offset(size.width, center.y), unit)
        drawLine(guide, Offset(center.x, 0f), Offset(center.x, size.height), unit)
        drawCircle(guide, 18f * unit, style = Stroke(unit))
        val tilt = Offset((side.value / 10f).coerceIn(-1f, 1f), (front.value / 10f).coerceIn(-1f, 1f))
        val bubble = center - tilt * (30f * unit)
        drawCircle(colors.accentContainer, 9f * unit, bubble)
        drawCircle(colors.accent, 9f * unit, bubble, style = Stroke(1.5f * unit))
    }
}
