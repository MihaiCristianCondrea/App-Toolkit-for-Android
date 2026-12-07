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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toolAccentOf
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ResultPill
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.Cookie16Shape
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import kotlin.math.abs

@Composable
fun LevelTool(pitch: Float, roll: Float, compact: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val animatedPitch = animateFloatAsState(
        targetValue = pitch,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "level-pitch",
    )
    val animatedRoll = animateFloatAsState(
        targetValue = roll,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "level-roll",
    )
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        Canvas(Modifier.size(if (compact) 112.dp else 200.dp).clip(Cookie16Shape)) {
            val currentPitch = animatedPitch.value
            val currentRoll = animatedRoll.value
            drawRect(colors.primaryContainer)
            drawLine(colors.onPrimaryContainer.copy(alpha = .25f), Offset(0f, center.y), Offset(size.width, center.y), 1.dp.toPx())
            drawLine(colors.onPrimaryContainer.copy(alpha = .25f), Offset(center.x, 0f), Offset(center.x, size.height), 1.dp.toPx())
            drawCircle(colors.onPrimaryContainer.copy(alpha = .4f), size.minDimension * .12f, style = Stroke(1.dp.toPx()))
            drawCircle(if (abs(currentPitch) < 1f && abs(currentRoll) < 1f) colors.primary else colors.secondary,
                size.minDimension * .075f, center + Offset(-currentRoll.coerceIn(-45f, 45f), -currentPitch.coerceIn(-45f, 45f)) * (size.minDimension * .4f / 45f))
        }
        if (compact) {
            Text("P: "+pitch.toInt()+"° · R: "+roll.toInt()+"°", style = MaterialTheme.typography.bodySmall)
        } else Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
            ResultPill("P: "+pitch.toInt()+"°", start = true)
            ResultPill("R: "+roll.toInt()+"°", start = false)
        }
    }
}

/**
 * The Quick Tools widget's level: guide lines edge to edge, a target ring and the bubble, in the
 * sensor tools' teal (the marketing kit's `levelDial(..., { ring: false, edge: true })`). The
 * bubble reaches the ring's edge at 10° of tilt, so small tilts read clearly at this size.
 */
@Composable
internal fun LevelFace(pitch: Float, roll: Float, modifier: Modifier = Modifier) {
    val colors = ToolCardDefaults.colors(accent = toolAccentOf(toolId = ToolkitTileIds.BUBBLE_LEVEL))
    val animatedPitch = animateFloatAsState(
        targetValue = pitch,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "level-face-pitch",
    )
    val animatedRoll = animateFloatAsState(
        targetValue = roll,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "level-face-roll",
    )
    Canvas(modifier) {
        val currentPitch = animatedPitch.value
        val currentRoll = animatedRoll.value
        val unit = size.minDimension / 100f
        val guide = colors.accent.copy(alpha = 0.5f)
        drawLine(guide, Offset(0f, center.y), Offset(size.width, center.y), unit)
        drawLine(guide, Offset(center.x, 0f), Offset(center.x, size.height), unit)
        drawCircle(guide, 18f * unit, style = Stroke(unit))
        val bubble = center + Offset(-(currentRoll / 10f).coerceIn(-1f, 1f), -(currentPitch / 10f).coerceIn(-1f, 1f)) * (30f * unit)
        drawCircle(colors.accentContainer, 9f * unit, bubble)
        drawCircle(colors.accent, 9f * unit, bubble, style = Stroke(1.5f * unit))
    }
}

