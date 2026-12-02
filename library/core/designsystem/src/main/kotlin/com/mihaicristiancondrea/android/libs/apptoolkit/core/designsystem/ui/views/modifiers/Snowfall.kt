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
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.SnowfallStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.loadAospSnowShader
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.updateAospSnowUniforms
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.AospWeatherRenderNode

/**
 * Applies the verbatim AOSP Android 17 `shaders/snow_effect.agsl` snow effect to this element's
 * content: atmospheric range conversion and subtle frost tint plus five parallax depth layers of
 * soft, irregular flakes sampled from `shaders/snow_flake_samples.agsl`.
 *
 * Wrap the content you want snowed over so the shader can composite flakes against its pixels. The
 * modifier takes no input: taps pass through untouched.
 *
 * Runs on Android 13 and later (via `GraphicsLayer.renderEffect` on hardware canvases). On older
 * Android versions where `RuntimeShader` is unavailable, this modifier draws the content unchanged
 * and schedules no frames.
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
 */
fun Modifier.snowfall(
    style: SnowfallStyle = SnowfallStyle(),
    enabled: Boolean = true,
): Modifier = this then SnowfallElement(style = style, enabled = enabled)

private data class SnowfallElement(
    val style: SnowfallStyle,
    val enabled: Boolean,
) : ModifierNodeElement<AospWeatherRenderNode<SnowfallStyle>>() {

    override fun create(): AospWeatherRenderNode<SnowfallStyle> = AospWeatherRenderNode(
        style = style,
        enabled = enabled,
        hasEffect = SnowfallStyle::hasSnow,
        timeSpeed = SnowfallStyle::effectiveSpeed,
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
        node.update(style = style, enabled = enabled)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "snowfall"
        properties["style"] = style
        properties["enabled"] = enabled
    }
}
