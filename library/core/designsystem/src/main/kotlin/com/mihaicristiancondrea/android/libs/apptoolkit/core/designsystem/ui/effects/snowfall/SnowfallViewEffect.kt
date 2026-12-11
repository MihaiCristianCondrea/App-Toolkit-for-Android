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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall

import android.os.Build
import android.view.View
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.AospWeatherViewEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.snowfallFallback

/**
 * Applies the verbatim AOSP Android 17 `shaders/snow_effect.agsl` `RenderEffect` directly to
 * [targetView] on Android 13 and later when hardware acceleration is active.
 *
 * Because the shader runs on [targetView] itself, AOSP's atmospheric range conversion, subtle
 * frost tint, and five parallax snow layers composite cleanly over the rendered UI pixels while
 * leaving touch dispatch, focus, and accessibility untouched.
 *
 * The frame loop follows Compose's frame clock, pauses automatically while the window is in the
 * background, and clears [targetView]'s render effect whenever [enabled] becomes false, the system
 * animator duration scale reaches zero, or this composable leaves composition. On older devices,
 * software views or shader failure, draws the Canvas fallback in this composable's overlay.
 *
 * @param targetView The optional host content view to composite with the AOSP snow shader.
 * @param style Intensity and speed parameters mapped to the snow shader uniforms.
 * @param enabled When false, removes any active snow render effect and stops frame updates.
 * @param darkSurface Whether the surface under the effect is dark. The Canvas fallback picks
 *   flake colors that stand apart from it; the AOSP shader path refracts the content and ignores it.
 */
@Composable
fun SnowfallViewEffect(
    targetView: View?,
    style: SnowfallStyle = SnowfallStyle(),
    enabled: Boolean = true,
    darkSurface: Boolean = isSystemInDarkTheme(),
) {
    if (!enabled || !style.hasSnow) return
    val useFallback = if (targetView == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        true
    } else {
        AospWeatherViewEffect(
            targetView = targetView,
            style = style,
            enabled = enabled,
            hasEffect = SnowfallStyle::hasSnow,
            timeSpeed = SnowfallStyle::effectiveSpeed,
            loadShader = { assets -> loadAospSnowShader(assets = assets) },
            updateUniforms = { widthPx, heightPx, density, timeSeconds, snowStyle ->
                updateAospSnowUniforms(
                    widthPx = widthPx,
                    heightPx = heightPx,
                    density = density,
                    timeSeconds = timeSeconds,
                    style = snowStyle,
                )
            },
        )
    }
    if (useFallback) {
        // A new tone needs new particles: the fallback reads its colors when it is created.
        key(darkSurface) {
            Box(modifier = Modifier.fillMaxSize().snowfallFallback(style = style, darkSurface = darkSurface))
        }
    }
}
