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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.fallback

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Draws the simulated snow without a RuntimeShader. */
internal class SnowfallRenderer {
    /**
     * A six-armed crystal with a pair of branches on each arm, in a unit-radius space.
     *
     * Built on first draw rather than up front: a graphics path needs the Android runtime, and the
     * motion itself is tested on the plain JVM.
     */
    private val crystalPath: Path by lazy(LazyThreadSafetyMode.NONE) {
        Path().apply {
            repeat(ARMS) { arm ->
                val angle = arm * (TWO_PI / ARMS)
                val dx = cos(angle)
                val dy = sin(angle)
                moveTo(0f, 0f)
                lineTo(dx, dy)
                val branchX = dx * BRANCH_POSITION
                val branchY = dy * BRANCH_POSITION
                for (side in SIDES) {
                    val branchAngle = angle + side * BRANCH_ANGLE
                    moveTo(branchX, branchY)
                    lineTo(
                        branchX + cos(branchAngle) * BRANCH_LENGTH,
                        branchY + sin(branchAngle) * BRANCH_LENGTH,
                    )
                }
            }
        }
    }

    private val crystalStroke = Stroke(width = CRYSTAL_STROKE, cap = StrokeCap.Round)

    fun draw(scope: DrawScope, simulation: SnowfallSimulation) {
        simulation.forEachFlake { color, center, radius, rotation, crystal ->
            if (crystal) {
                scope.translate(left = center.x, top = center.y) {
                    rotate(degrees = rotation, pivot = Offset.Zero) {
                        scale(scale = radius, pivot = Offset.Zero) {
                            drawPath(path = crystalPath, color = color, style = crystalStroke)
                        }
                    }
                }
            } else {
                scope.drawCircle(color = color, radius = radius, center = center)
            }
        }
    }

    private companion object {
        const val TWO_PI: Float = (2 * PI).toFloat()
        const val CRYSTAL_STROKE: Float = 0.2f
        const val ARMS: Int = 6
        const val BRANCH_POSITION: Float = 0.55f
        const val BRANCH_LENGTH: Float = 0.35f
        const val BRANCH_ANGLE: Float = (PI / 4).toFloat()
        val SIDES: FloatArray = floatArrayOf(-1f, 1f)
    }
}
