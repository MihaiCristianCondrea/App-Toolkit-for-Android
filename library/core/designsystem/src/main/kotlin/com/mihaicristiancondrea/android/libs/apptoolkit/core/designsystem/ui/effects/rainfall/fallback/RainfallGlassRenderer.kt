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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.fallback

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import kotlin.math.atan
import kotlin.math.roundToInt

/** Draws the trail, body and highlights of a slow droplet on the nearest plane. */
internal class RainfallGlassRenderer {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, -1f, 0f, 0f, 0x00FFFFFF, 0x66D2E5FA, Shader.TileMode.CLAMP,
        )
    }

    fun draw(canvas: Canvas, x: Float, y: Float, length: Float, width: Float, slant: Float, argb: Int) {
        val depthAlpha = argb ushr 24
        val radius = width * 1.65f
        val beadHeight = minOf(radius * 1.45f, length * 0.38f)
        val save = canvas.save()
        try {
            canvas.translate(x, y)
            canvas.rotate(-atan(slant) * (180f / Math.PI.toFloat()))
            canvas.scale(radius, length)
            trailPaint.alpha = depthAlpha / 2
            canvas.drawOval(-0.45f, -1f, 0.45f, 0f, trailPaint)

            canvas.scale(1f, beadHeight / length)
            paint.color = ((depthAlpha * 0.35f).roundToInt() shl 24) or 0x172639
            canvas.drawOval(-1f, -0.92f, 1f, 1f, paint)
            paint.color = ((depthAlpha * 0.64f).roundToInt() shl 24) or (argb and 0x00FFFFFF)
            canvas.drawOval(-0.86f, -1f, 0.78f, 0.66f, paint)
            paint.color = ((depthAlpha * 0.86f).roundToInt() shl 24) or 0xF5FAFF
            canvas.drawOval(-0.6f, -0.79f, 0.1f, -0.49f, paint)
        } finally {
            canvas.restoreToCount(save)
        }
    }
}
