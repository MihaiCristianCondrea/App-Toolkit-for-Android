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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.extensions

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.util.lerp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.constants.LevelConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.constants.LevelDrawingConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.styles.LevelColors
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sign

/**
 * A tube around the origin, [length] long, with its bubble where a tilt of [degrees] takes it. The bubble
 * fits between the two marks while the tube is level.
 *
 * @param round How far the tube has lost its corners, from 0 to 1.
 * @param level How far it has the colours of a level tube, from 0 to 1.
 */
internal fun DrawScope.drawLevelTube(
    length: Float,
    degrees: Float,
    round: Float,
    level: Float,
    colors: LevelColors,
) {
    val thickness = LevelDrawingConstants.TUBE
    val bubble = Size(LevelDrawingConstants.TUBE_BUBBLE_LENGTH, LevelDrawingConstants.TUBE_BUBBLE_THICKNESS)
    val travel = (length - bubble.width) / 2f - 10f
    val mark = bubble.width / 2f + abs(bubbleShift(LevelConstants.LEVEL_DEGREES, travel)) + 2f
    drawRoundRect(
        color = colors.face(level),
        topLeft = Offset(-length / 2f, -thickness / 2f),
        size = Size(length, thickness),
        cornerRadius = CornerRadius(lerp(20f, thickness / 2f, round)),
    )
    for (x in floatArrayOf(-mark, mark)) {
        drawLevelMark(colors.mark(level), Offset(x, -thickness / 2f), Offset(x, thickness / 2f))
    }
    drawRoundRect(
        color = colors.bubble(level),
        topLeft = Offset(bubbleShift(degrees, travel) - bubble.width / 2f, -bubble.height / 2f),
        size = bubble,
        cornerRadius = CornerRadius(bubble.height / 2f),
    )
}

/**
 * The vial for both directions, around the origin and in the shape of [face]. While the phone lies on its
 * back, the bubble moves both ways. When the phone stands up, the bubble grows into the liquid below a
 * horizon that stays horizontal.
 *
 * @param check The check that shows in the bubble, or on the horizon, while both directions are level.
 */
internal fun DrawScope.drawLevelVial(face: Path, check: Path, motion: LevelMotion, colors: LevelColors) {
    val radius = LevelDrawingConstants.VIAL_RADIUS
    val travel = radius - LevelDrawingConstants.BUBBLE - 18f
    val standing = motion.standing
    val lying = 1f - standing
    val tilt = hypot(motion.side, motion.front)
    val away = if (tilt > 0f) abs(bubbleShift(tilt, travel)) / tilt * lying else 0f
    val bubble = Offset(-motion.side, -motion.front) * away
    val size = LevelDrawingConstants.BUBBLE * LevelDrawingConstants.LIQUID_GROWTH.pow(standing)
    val depth = size - LevelDrawingConstants.BUBBLE * lying + bubbleShift(motion.front, travel) * standing
    val pull = hypot(motion.downX, motion.downY).coerceAtLeast(0.01f)
    val center = bubble + Offset(motion.downX, motion.downY) * (depth / pull)
    val flat = max(0f, 1f - standing * 2f)
    val upright = (standing * 2f - 1f).coerceIn(0f, 1f)
    val mark = colors.mark(motion.level)

    drawPath(face, colors.face(motion.level))
    clipPath(face) {
        if (flat > 0f) {
            val faded = mark.copy(alpha = mark.alpha * flat)
            drawLevelMark(faded, Offset(-radius, 0f), Offset(radius, 0f))
            drawLevelMark(faded, Offset(0f, -radius), Offset(0f, radius))
            val target = LevelDrawingConstants.BUBBLE + abs(bubbleShift(LevelConstants.LEVEL_DEGREES, travel)) + 6f
            drawCircle(faded, target, Offset.Zero, style = Stroke(width = 1.5f))
        }
        if (upright > 0f) drawLevelRim(mark.copy(alpha = mark.alpha * upright))
        drawCircle(colors.liquid(motion.level, upright), size, center)
        if (upright > 0f) {
            val liquid = Path().apply { addOval(Rect(center, size)) }
            clipPath(liquid) {
                val liquidMark = colors.liquidMark()
                drawLevelRim(liquidMark.copy(alpha = liquidMark.alpha * upright))
            }
        }
    }
    val checkScale = max(0f, motion.check) * lerp(1.3f, 3f, standing)
    withTransform({
        translate(bubble.x, bubble.y)
        scale(checkScale, checkScale, Offset.Zero)
    }) {
        drawPath(check, colors.check(upright))
    }
}

/** Marks on the rim at the horizon and at 15, 30 and 45 degrees to either side of it. */
private fun DrawScope.drawLevelRim(color: Color) {
    val radius = LevelDrawingConstants.VIAL_RADIUS
    for (side in floatArrayOf(0f, 180f)) {
        for (tilt in floatArrayOf(-45f, -30f, -15f, 0f, 15f, 30f, 45f)) {
            rotate(side + tilt, Offset.Zero) {
                drawLevelMark(color, Offset(radius - if (tilt == 0f) 40f else 30f, 0f), Offset(radius - 18f, 0f))
            }
        }
    }
}

private fun DrawScope.drawLevelMark(color: Color, start: Offset, end: Offset) {
    drawLine(color, start, end, strokeWidth = 1.5f, cap = StrokeCap.Round)
}

/** How far a bubble goes for a tilt. Small tilts move it most, and it never leaves its glass. */
private fun bubbleShift(degrees: Float, travel: Float): Float =
    -sign(degrees) * travel * (1f - exp(-abs(degrees) / 8f))
