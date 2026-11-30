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

import android.graphics.Paint
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi

/** A transparent streak profile multiplied by each drop's vertex color. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun createRainfallStreakPaint(): Paint? =
    try {
        Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = RuntimeShader(STREAK_SHADER) }
    } catch (_: IllegalArgumentException) {
        null
    }

private const val STREAK_SHADER = """
    half4 main(float2 uv) {
        float time = clamp(uv.y, 0.0, 1.0);
        float tip = clamp((time - 0.86) / 0.14, 0.0, 1.0);
        float radius = (0.10 + 0.80 * smoothstep(0.0, 0.84, time)) * sqrt(1.0 - tip * tip);
        float edge = 1.0 - smoothstep(radius * 0.72, radius + 0.07, abs(uv.x));
        float fade = smoothstep(0.08, 0.88, time) * (1.0 - smoothstep(0.95, 1.0, time));
        float light = 0.76 + 0.24 * (1.0 - smoothstep(0.12, 0.70, abs(uv.x + 0.24)));
        half opacity = half(edge * fade);
        return half4(half3(half(light) * opacity), opacity);
    }
"""
