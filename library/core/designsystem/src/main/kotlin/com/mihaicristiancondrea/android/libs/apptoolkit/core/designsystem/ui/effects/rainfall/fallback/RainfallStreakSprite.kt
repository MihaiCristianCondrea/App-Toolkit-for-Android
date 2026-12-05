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
        val along = (row + 0.5f) / height
        for (column in 0 until width) {
            val across = 2f * (column + 0.5f) / width - 1f
            val ovalY = 2f * along - 1f + 0.22f * across * across
            val body = 1f - sqrt(across * across + ovalY * ovalY)
            val fade = smoothStep(0f, 0.72f, body) * (0.50f + 0.50f * along)
            val light = 0.65f + 0.35f * (1f - smoothStep(0.10f, 0.58f, abs(across + 0.18f)))
            val alpha = (fade * 255).roundToInt()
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
