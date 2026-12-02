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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather

import android.content.res.AssetManager
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.WeatherEffectsConstants
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive

/**
 * Drives an AOSP Android 17 weather [RenderEffect] directly on [targetView] on Android 13 and
 * later while hardware acceleration and system animations are active.
 */
@Composable
internal fun <S : Any> AospWeatherViewEffect(
    targetView: View,
    style: S,
    enabled: Boolean,
    hasEffect: (S) -> Boolean,
    timeSpeed: (S) -> Float,
    loadShader: (AssetManager) -> RuntimeShader?,
    updateUniforms: RuntimeShader.(
        widthPx: Float,
        heightPx: Float,
        density: Float,
        timeSeconds: Float,
        style: S,
    ) -> Unit,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val currentStyle: S by rememberUpdatedState(newValue = style)
    val active: Boolean = hasEffect(style)
    val timeHolder: WeatherTimeHolder = remember(targetView) { WeatherTimeHolder() }

    DisposableEffect(targetView) {
        onDispose {
            targetView.setRenderEffect(null)
        }
    }

    LaunchedEffect(targetView, enabled, active) {
        if (!enabled || !active) {
            targetView.setRenderEffect(null)
            return@LaunchedEffect
        }

        val shader: RuntimeShader = loadShader(targetView.context.assets) ?: run {
            targetView.setRenderEffect(null)
            return@LaunchedEffect
        }
        val motionScale: MotionDurationScale? = currentCoroutineContext()[MotionDurationScale]

        try {
            snapshotFlow { motionScale?.scaleFactor != 0f }.collectLatest { motionEnabled ->
                if (!motionEnabled) {
                    targetView.setRenderEffect(null)
                    return@collectLatest
                }

                var lastFrameNanos = -1L
                while (currentCoroutineContext().isActive) {
                    withFrameNanos { frameNanos ->
                        if (lastFrameNanos >= 0L) {
                            timeHolder.elapsedSeconds = advanceAospWeatherTimeSeconds(
                                currentSeconds = timeHolder.elapsedSeconds,
                                deltaNanos = frameNanos - lastFrameNanos,
                                speed = timeSpeed(currentStyle),
                            )
                        }
                        lastFrameNanos = frameNanos

                        val width: Int = targetView.width
                        val height: Int = targetView.height
                        if ((width > 0) && (height > 0) && targetView.isHardwareAccelerated) {
                            shader.updateUniforms(
                                width.toFloat(),
                                height.toFloat(),
                                targetView.resources.displayMetrics.density,
                                timeHolder.elapsedSeconds,
                                currentStyle,
                            )
                            targetView.setRenderEffect(
                                RenderEffect.createRuntimeShaderEffect(
                                    shader,
                                    WeatherEffectsConstants.AOSP_WEATHER_BACKGROUND_UNIFORM,
                                ),
                            )
                        } else {
                            targetView.setRenderEffect(null)
                        }
                    }
                }
            }
        } finally {
            targetView.setRenderEffect(null)
        }
    }
}

private class WeatherTimeHolder {
    var elapsedSeconds: Float = 0f
}
