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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall

import android.graphics.Canvas
import android.graphics.Paint

/** Batches projected streaks in depth order with reusable position, UV and color buffers. */
internal class RainfallStreakBatch {
    private var positions = FloatArray(0)
    private var textureCoordinates = FloatArray(0)
    private var colors = IntArray(0)
    private var used = 0

    fun reset(capacity: Int) {
        used = 0
        val required = capacity * QUAD_COORDINATES.size
        if (positions.size >= required) return
        positions = FloatArray(required)
        textureCoordinates = FloatArray(required) { QUAD_COORDINATES[it % QUAD_COORDINATES.size] }
        colors = IntArray(required / 2)
    }

    fun add(
        headX: Float,
        headY: Float,
        length: Float,
        drift: Float,
        normalX: Float,
        normalY: Float,
        argb: Int,
    ) {
        val tailX = headX - drift
        val tailY = headY - length
        vertex(tailX - normalX, tailY - normalY)
        vertex(tailX + normalX, tailY + normalY)
        vertex(headX + normalX, headY + normalY)
        vertex(tailX - normalX, tailY - normalY)
        vertex(headX + normalX, headY + normalY)
        vertex(headX - normalX, headY - normalY)
        colors.fill(argb, (used - QUAD_COORDINATES.size) / 2, used / 2)
    }

    fun draw(canvas: Canvas, paint: Paint) {
        if (used > 0) {
            canvas.drawVertices(
                Canvas.VertexMode.TRIANGLES,
                used,
                positions, 0,
                textureCoordinates, 0,
                colors, 0,
                null, 0, 0,
                paint,
            )
        }
    }

    private fun vertex(x: Float, y: Float) {
        positions[used++] = x
        positions[used++] = y
    }

    private companion object {
        val QUAD_COORDINATES = floatArrayOf(-1f, 0f, 1f, 0f, 1f, 1f, -1f, 0f, 1f, 1f, -1f, 1f)
    }
}
