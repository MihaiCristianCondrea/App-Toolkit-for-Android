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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers

import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.RainfallStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.loadAospRainShader
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.updateAospRainUniforms
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.AospWeatherRenderNode

/**
 * Applies the verbatim AOSP Android 17 `shaders/rain_shower_layer.agsl` rain effect to this
 * element's content: three depth layers of wind-swept streaks, two layers of sliding glass
 * droplets with sticky trails, static evaporating droplets, and optical refraction.
 *
 * Wrap the content you want rained over so the shader can sample and refract its pixels. The
 * modifier takes no input: taps pass through untouched.
 *
 * Runs on Android 13 and later (via `GraphicsLayer.renderEffect` on hardware canvases). On older
 * Android versions where `RuntimeShader` is unavailable, this modifier draws the content unchanged
 * and schedules no frames.
 *
 * Only the draw phase runs per frame. Nothing recomposes or re-measures while rain falls, and the
 * frame loop follows the composition's frame clock, stopping while the window is in the background
 * or when the system animation scale is zero.
 *
 * ```
 * Box(Modifier.fillMaxSize().rainfall()) {
 *     ScreenContent()
 * }
 * ```
 *
 * @param style Intensity and speed parameters for the AOSP shader.
 * @param enabled When false nothing is drawn and no frames are requested.
 */
fun Modifier.rainfall(
    style: RainfallStyle = RainfallStyle(),
    enabled: Boolean = true,
): Modifier = this then RainfallElement(style = style, enabled = enabled)

private data class RainfallElement(
    val style: RainfallStyle,
    val enabled: Boolean,
) : ModifierNodeElement<AospWeatherRenderNode<RainfallStyle>>() {

    override fun create(): AospWeatherRenderNode<RainfallStyle> = AospWeatherRenderNode(
        style = style,
        enabled = enabled,
        hasEffect = RainfallStyle::hasRain,
        timeSpeed = RainfallStyle::speed,
        loadShader = { assets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                loadAospRainShader(assets = assets)
            } else {
                null
            }
        },
        updateUniforms = { widthPx, heightPx, density, timeSeconds, rainStyle ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                updateAospRainUniforms(
                    widthPx = widthPx,
                    heightPx = heightPx,
                    density = density,
                    timeSeconds = timeSeconds,
                    style = rainStyle,
                )
            }
        },
    )

    override fun update(node: AospWeatherRenderNode<RainfallStyle>) {
        node.update(style = style, enabled = enabled)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "rainfall"
        properties["style"] = style
        properties["enabled"] = enabled
    }
}
