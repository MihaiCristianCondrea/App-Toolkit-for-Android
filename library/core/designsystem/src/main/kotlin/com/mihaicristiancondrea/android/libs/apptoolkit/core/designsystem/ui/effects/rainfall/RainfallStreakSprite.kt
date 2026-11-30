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
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Rasterizes the AGSL streak profile for software rendering and Android versions before 13. */
internal fun createRainfallStreakSprite(tint: Int): Bitmap {
    val width = 16
    val height = 64
    val pixels = IntArray(width * height)
    for (row in 0 until height) {
        val time = (row + 0.5f) / height
        val tip = ((time - 0.86f) / 0.14f).coerceIn(0f, 1f)
        val radius = (0.10f + 0.80f * smoothStep(0f, 0.84f, time)) * sqrt(1f - tip * tip)
        val fade = smoothStep(0.08f, 0.88f, time) * (1f - smoothStep(0.95f, 1f, time))
        for (column in 0 until width) {
            val x = 2f * (column + 0.5f) / width - 1f
            val edge = 1f - smoothStep(radius * 0.72f, radius + 0.07f, abs(x))
            val light = 0.76f + 0.24f * (1f - smoothStep(0.12f, 0.70f, abs(x + 0.24f)))
            val alpha = (edge * fade * 255).roundToInt()
            val red = ((tint ushr 16 and 255) * light).roundToInt()
            val green = ((tint ushr 8 and 255) * light).roundToInt()
            val blue = ((tint and 255) * light).roundToInt()
            pixels[row * width + column] = (alpha shl 24) or (red shl 16) or (green shl 8) or blue
        }
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}

private fun smoothStep(low: Float, high: Float, value: Float): Float {
    val t = ((value - low) / (high - low)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}
