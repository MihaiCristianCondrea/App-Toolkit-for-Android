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

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.os.Build
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Paints the particle state after content. The shader and fallback share the same streak bounds. */
internal class RainfallRenderer(style: RainfallStyle) {
    private val palette = IntArray(style.colors.size) { style.colors[it].toArgb() }
    private val streakBatch = RainfallStreakBatch()
    private val acceleratedPaint by lazy(LazyThreadSafetyMode.NONE) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) createRainfallStreakPaint() else null
    }
    private val sprites = arrayOfNulls<Bitmap>(palette.size)
    private val spritePaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val spriteMatrix = Matrix()
    private val matrixValues = FloatArray(9).apply { this[Matrix.MPERSP_2] = 1f }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val sprayPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val splashThickness = style.thickness.value
    private val glassRenderer = RainfallGlassRenderer()

    fun draw(scope: DrawScope, simulation: RainfallSimulation) {
        val canvas = scope.drawContext.canvas.nativeCanvas
        val save = canvas.save()
        try {
            canvas.clipRect(0f, 0f, scope.size.width, scope.size.height)
            val gpuPaint = if (canvas.isHardwareAccelerated) acceleratedPaint else null
            if (gpuPaint != null) streakBatch.reset(capacity = simulation.dropCount)
            simulation.forEachStreak { x, y, length, width, slant, tint, color ->
                val halfWidth = 0.65f * width / sqrt(1f + slant * slant)
                val normalY = -halfWidth * slant
                val drift = length * slant
                if (gpuPaint != null) {
                    streakBatch.add(x, y, length, drift, halfWidth, normalY, color)
                } else {
                    drawSprite(canvas, x, y, length, drift, halfWidth, normalY, tint, color)
                }
            }
            if (gpuPaint != null) streakBatch.draw(canvas = canvas, paint = gpuPaint)

            val impactStroke = (splashThickness * scope.density * 0.55f).coerceAtLeast(0.5f)
            simulation.forEachSplash { x, y, size, progress, color ->
                drawSplash(canvas, x, y, size, progress, impactStroke, color)
            }
            simulation.forEachGlassDrop { x, y, length, width, slant, color ->
                glassRenderer.draw(canvas, x, y, length, width, slant, color)
            }
        } finally {
            canvas.restoreToCount(save)
        }
    }

    private fun drawSprite(
        canvas: Canvas,
        headX: Float,
        headY: Float,
        length: Float,
        drift: Float,
        normalX: Float,
        normalY: Float,
        tintIndex: Int,
        argb: Int,
    ) {
        val sprite = sprites[tintIndex] ?: createRainfallStreakSprite(palette[tintIndex]).also {
            sprites[tintIndex] = it
        }
        matrixValues[Matrix.MSCALE_X] = 2f * normalX / sprite.width
        matrixValues[Matrix.MSKEW_X] = drift / sprite.height
        matrixValues[Matrix.MTRANS_X] = headX - drift - normalX
        matrixValues[Matrix.MSKEW_Y] = 2f * normalY / sprite.width
        matrixValues[Matrix.MSCALE_Y] = length / sprite.height
        matrixValues[Matrix.MTRANS_Y] = headY - length - normalY
        spriteMatrix.setValues(matrixValues)
        spritePaint.alpha = argb ushr 24
        canvas.drawBitmap(sprite, spriteMatrix, spritePaint)
    }

    private fun drawSplash(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        progress: Float,
        impactStroke: Float,
        argb: Int,
    ) {
        val remaining = 1f - progress
        val fade = remaining * remaining
        val radius = size * (0.15f + 0.85f * (1f - fade))
        val flatRadius = radius * 0.28f
        ringPaint.strokeWidth = impactStroke * (0.65f + 0.35f * remaining)
        ringPaint.color = argb.withOpacity(fade * 0.36f)
        canvas.drawArc(x - radius, y - flatRadius, x + radius, y + flatRadius, 195f, 140f, false, ringPaint)
        ringPaint.color = argb.withOpacity(fade * 0.82f)
        canvas.drawArc(x - radius, y - flatRadius, x + radius, y + flatRadius, 20f, 145f, false, ringPaint)

        if (progress < 0.42f) {
            val sprayTime = progress / 0.42f
            val lift = size * 1.6f * sprayTime * (1f - sprayTime)
            val spread = size * (0.12f + sprayTime * 0.42f)
            val bead = (impactStroke * (0.8f - 0.4f * sprayTime)).coerceAtLeast(0.5f)
            sprayPaint.color = argb.withOpacity((1f - sprayTime) * 0.7f)
            canvas.drawCircle(x - spread, y - lift, bead, sprayPaint)
            canvas.drawCircle(x + spread * 0.83f, y - lift * 0.72f, bead * 0.8f, sprayPaint)
        }
    }

    private fun Int.withOpacity(multiplier: Float): Int =
        (this and 0x00FFFFFF) or (((this ushr 24) * multiplier).roundToInt() shl 24)
}
