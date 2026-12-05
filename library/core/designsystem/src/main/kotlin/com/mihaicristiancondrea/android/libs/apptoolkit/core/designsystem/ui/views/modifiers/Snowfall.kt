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
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.SnowfallStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.loadAospSnowShader
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.updateAospSnowUniforms
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.fallback.SnowfallFallbackStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.fallback.SnowfallSimulation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.AospWeatherRenderNode

/**
 * Applies the verbatim AOSP Android 17 `shaders/snow_effect.agsl` snow effect to this element's
 * content: atmospheric range conversion and subtle frost tint plus five parallax depth layers of
 * soft, irregular flakes sampled from `shaders/snow_flake_samples.agsl`.
 *
 * Wrap the content you want snowed over so the shader can composite flakes against its pixels. The
 * modifier takes no input: taps pass through untouched.
 *
 * Uses the AOSP shader on Android 13+ hardware canvases and a Canvas fallback on older devices,
 * software canvases or when shader setup fails.
 *
 * Only the draw phase runs per frame. Nothing recomposes or re-measures while snow falls, and the
 * frame loop follows the composition's frame clock, stopping while the window is in the background
 * or when the system animation scale is zero.
 *
 * ```
 * Box(Modifier.fillMaxSize().snowfall()) {
 *     ScreenContent()
 * }
 * ```
 *
 * @param style Intensity and speed parameters for the AOSP shader.
 * @param enabled When false nothing is drawn and no frames are requested.
 * @param darkSurface Whether the surface under the effect is dark. The
 * Canvas fallback draws white flakes on dark surfaces and cold blue-grey ones on light ones.
 * A modifier cannot read the theme, so pass the content's own, such as `isSystemInDarkTheme()`,
 * which the View effects use by default. A change swaps the fallback colors and keeps the effect
 * running.
 */
fun Modifier.snowfall(
    style: SnowfallStyle = SnowfallStyle(),
    enabled: Boolean = true,
    darkSurface: Boolean = true,
): Modifier = this then SnowfallElement(style = style, enabled = enabled, darkSurface = darkSurface)

/**
 * Draws only the Canvas snow fallback. [darkSurface] picks flake colors that stand apart from the
 * surface underneath: white on dark surfaces, cold blue-grey on light ones.
 */
internal fun Modifier.snowfallFallback(style: SnowfallStyle, darkSurface: Boolean): Modifier =
    this then SnowfallElement(style = style, enabled = true, fallbackOnly = true, darkSurface = darkSurface)

private data class SnowfallElement(
    val style: SnowfallStyle,
    val enabled: Boolean,
    val fallbackOnly: Boolean = false,
    val darkSurface: Boolean = true,
) : ModifierNodeElement<AospWeatherRenderNode<SnowfallStyle>>() {

    override fun create(): AospWeatherRenderNode<SnowfallStyle> = AospWeatherRenderNode(
        style = style,
        enabled = enabled,
        hasEffect = SnowfallStyle::hasSnow,
        timeSpeed = SnowfallStyle::effectiveSpeed,
        fallbackSpeed = SnowfallStyle::speed,
        createFallback = { snowStyle, onDarkSurface ->
            SnowfallSimulation(
                style = SnowfallFallbackStyle(
                    density = snowStyle.intensity,
                    colors = if (onDarkSurface) {
                        listOf(Color(0xFFDCE9F5), Color.White)
                    } else {
                        listOf(Color(0xFF8FAACB), Color(0xFFA9C0DB))
                    },
                ),
            )
        },
        fallbackOnly = fallbackOnly,
        darkSurface = darkSurface,
        loadShader = { assets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                loadAospSnowShader(assets = assets)
            } else {
                null
            }
        },
        updateUniforms = { widthPx, heightPx, density, timeSeconds, snowStyle ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                updateAospSnowUniforms(
                    widthPx = widthPx,
                    heightPx = heightPx,
                    density = density,
                    timeSeconds = timeSeconds,
                    style = snowStyle,
                )
            }
        },
    )

    override fun update(node: AospWeatherRenderNode<SnowfallStyle>) {
        node.update(style = style, enabled = enabled, fallbackOnly = fallbackOnly, darkSurface = darkSurface)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "snowfall"
        properties["style"] = style
        properties["enabled"] = enabled
        properties["darkSurface"] = darkSurface
    }
}
