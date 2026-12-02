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

import android.os.Build
import android.view.View
import androidx.compose.runtime.Composable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.AospWeatherViewEffect

/**
 * Applies the verbatim AOSP Android 17 `shaders/rain_shower_layer.agsl` `RenderEffect` directly to
 * [targetView] on Android 13 and later when hardware acceleration is active.
 *
 * Because the shader runs on [targetView] itself, glass droplets optically refract the rendered
 * UI pixels inside that view hierarchy while leaving touch dispatch, focus, and accessibility
 * untouched.
 *
 * The frame loop follows Compose's frame clock, pauses automatically while the window is in the
 * background, and clears [targetView]'s render effect whenever [enabled] becomes false, the system
 * animator duration scale reaches zero, or this composable leaves composition. On API levels below
 * 33 or non-hardware-accelerated views this composable does nothing.
 *
 * @param targetView The host content view to refract with the AOSP rain shader.
 * @param style Intensity and speed parameters mapped to the rain shader uniforms.
 * @param enabled When false, removes any active rain render effect and stops frame updates.
 */
@Composable
fun RainfallViewEffect(
    targetView: View,
    style: RainfallStyle = RainfallStyle(),
    enabled: Boolean = true,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    AospWeatherViewEffect(
        targetView = targetView,
        style = style,
        enabled = enabled,
        hasEffect = RainfallStyle::hasRain,
        timeSpeed = RainfallStyle::speed,
        loadShader = { assets -> loadAospRainShader(assets = assets) },
        updateUniforms = { widthPx, heightPx, density, timeSeconds, rainStyle ->
            updateAospRainUniforms(
                widthPx = widthPx,
                heightPx = heightPx,
                density = density,
                timeSeconds = timeSeconds,
                style = rainStyle,
            )
        },
    )
}
