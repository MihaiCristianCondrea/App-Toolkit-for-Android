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
        float along = clamp(uv.y, 0.0, 1.0);
        float across = uv.x;
        float ovalY = 2.0 * along - 1.0 + 0.22 * across * across;
        float body = 1.0 - length(float2(across, ovalY));
        float fade = smoothstep(0.0, 0.72, body) * (0.50 + 0.50 * along);
        float light = 0.65 + 0.35 * (1.0 - smoothstep(0.10, 0.58, abs(across + 0.18)));
        half opacity = half(fade);
        return half4(half3(half(light) * opacity), opacity);
    }
"""
