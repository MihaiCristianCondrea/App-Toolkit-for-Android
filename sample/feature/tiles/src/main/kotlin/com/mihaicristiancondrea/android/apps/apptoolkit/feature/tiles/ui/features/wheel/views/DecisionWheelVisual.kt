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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.views

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.states.WheelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.transformers.wheelSliceColor
import kotlin.math.cos
import kotlin.math.sin

/**
 * The wheel with a slice for each choice, turning while it spins and calling [onSettled] when it
 * stops. A [compact] wheel, for a card, has no labels and no haptics.
 *
 * Without choices it shows two halves. The third fill mixes the primary colour into the surface
 * instead of using transparency, so it looks the same on any card.
 */
@Composable
internal fun DecisionWheelVisual(state: WheelToolUiState, compact: Boolean = false, onSettled: () -> Unit = {}) {
    val rotation = remember { Animatable(state.rotation) }
    val latestSettled by rememberUpdatedState(onSettled)
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(state.target, state.spinning) {
        if (state.spinning) {
            rotation.animateTo(state.target, tween(3000, easing = CubicBezierEasing(0.12f, 0.7f, 0.12f, 1f)))
            if (!compact) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            latestSettled()
        } else rotation.snapTo(state.rotation)
    }
    val colors = MaterialTheme.colorScheme
    val fills = listOf(colors.primary, colors.primaryContainer, lerp(colors.surface, colors.primary, 0.24f))
    val inks = listOf(colors.onPrimary, colors.onPrimaryContainer, colors.onSurface)
    val measurer = rememberTextMeasurer()
    val textStyle = MaterialTheme.typography.labelSmall
    val items = remember(state.choices) { state.choices.take(12) }
    val measuredLabels = remember(items, compact, textStyle, inks) {
        if (compact || items.size < 2) emptyList()
        else items.mapIndexed { index, text ->
            measurer.measure(text.take(12), textStyle.copy(color = inks[wheelSliceColor(index = index, count = items.size)]))
        }
    }
    val pointerPath = remember { Path() }
    Canvas(Modifier.size(if (compact) 136.dp else 248.dp)) {
        val radius = size.minDimension / 2f - 8.dp.toPx()
        drawCircle(colors.surface, radius + 6.dp.toPx())
        if (items.size < 2) {
            for (half in 0..1) {
                drawArc(
                    color = fills[half],
                    startAngle = -90f + half * 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = center - Offset(x = radius, y = radius),
                    size = Size(width = radius * 2, height = radius * 2),
                )
            }
        }
        if (items.size >= 2) rotate(rotation.value) {
            val sweep = 360f / items.size
            items.forEachIndexed { index, _ ->
                drawArc(
                    color = fills[wheelSliceColor(index = index, count = items.size)],
                    startAngle = -90f + index * sweep,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = center - Offset(x = radius, y = radius),
                    size = Size(width = radius * 2, height = radius * 2),
                )
                if (!compact) {
                    val angle = Math.toRadians((-90f + (index + .5f) * sweep).toDouble())
                    val label = measuredLabels[index]
                    val p = center + Offset(cos(angle).toFloat(),sin(angle).toFloat()) * radius * .6f
                    drawText(label, topLeft = p - Offset(label.size.width / 2f,label.size.height / 2f))
                }
            }
        }
        drawCircle(colors.surface, 16.dp.toPx())
        drawCircle(colors.primary, 5.dp.toPx())
        pointerPath.reset()
        pointerPath.moveTo(center.x - 9.dp.toPx(), 0f)
        pointerPath.lineTo(center.x + 9.dp.toPx(), 0f)
        pointerPath.lineTo(center.x, 18.dp.toPx())
        pointerPath.close()
        drawPath(pointerPath, colors.primary)
    }
}
