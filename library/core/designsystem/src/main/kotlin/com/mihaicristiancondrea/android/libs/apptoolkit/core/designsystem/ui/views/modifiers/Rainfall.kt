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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.RainfallStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.loadAospRainShader
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.updateAospRainUniforms
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.fallback.RainfallFallbackStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.fallback.RainfallSimulation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.AospWeatherRenderNode

/**
 * Applies the verbatim AOSP Android 17 `shaders/rain_shower_layer.agsl` rain effect to this
 * element's content: three depth layers of wind-swept streaks, two layers of sliding glass
 * droplets with sticky trails, static evaporating droplets, and optical refraction.
 *
 * Wrap the content you want rained over so the shader can sample and refract its pixels. The
 * modifier takes no input: taps pass through untouched.
 *
 * Uses the AOSP shader on Android 13+ hardware canvases and a Canvas fallback on older devices,
 * software canvases or when shader setup fails.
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
 * @param darkSurface Whether the surface under the effect is dark. The
 * Canvas fallback draws pale drops on dark surfaces and deeper slate-blue ones on light ones.
 * A modifier cannot read the theme, so pass the content's own, such as `isSystemInDarkTheme()`,
 * which the View effects use by default. A change swaps the fallback colors and keeps the effect
 * running.
 */
fun Modifier.rainfall(
    style: RainfallStyle = RainfallStyle(),
    enabled: Boolean = true,
    darkSurface: Boolean = true,
): Modifier = this then RainfallElement(style = style, enabled = enabled, darkSurface = darkSurface)

/**
 * Draws only the Canvas rain fallback. [darkSurface] picks drop colors that stand apart from the
 * surface underneath: pale on dark surfaces, deeper slate-blue on light ones.
 */
internal fun Modifier.rainfallFallback(style: RainfallStyle, darkSurface: Boolean): Modifier =
    this then RainfallElement(style = style, enabled = true, fallbackOnly = true, darkSurface = darkSurface)

private data class RainfallElement(
    val style: RainfallStyle,
    val enabled: Boolean,
    val fallbackOnly: Boolean = false,
    val darkSurface: Boolean = true,
) : ModifierNodeElement<AospWeatherRenderNode<RainfallStyle>>() {

    override fun create(): AospWeatherRenderNode<RainfallStyle> = AospWeatherRenderNode(
        style = style,
        enabled = enabled,
        hasEffect = RainfallStyle::hasRain,
        timeSpeed = RainfallStyle::speed,
        fallbackSpeed = RainfallStyle::speed,
        createFallback = { rainStyle, onDarkSurface ->
            RainfallSimulation(
                style = if (onDarkSurface) {
                    RainfallFallbackStyle(density = rainStyle.intensity)
                } else {
                    RainfallFallbackStyle(
                        density = rainStyle.intensity,
                        colors = listOf(Color(0xFF5E7A99), Color(0xFF7890AD)),
                    )
                },
            )
        },
        fallbackOnly = fallbackOnly,
        darkSurface = darkSurface,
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
        node.update(style = style, enabled = enabled, fallbackOnly = fallbackOnly, darkSurface = darkSurface)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "rainfall"
        properties["style"] = style
        properties["enabled"] = enabled
        properties["darkSurface"] = darkSurface
    }
}
