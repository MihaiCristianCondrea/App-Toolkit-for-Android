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
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
 * later while hardware acceleration and system animations are active. Returns true only when
 * the caller must draw its Canvas fallback in the overlay.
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
): Boolean {
    val active = enabled && hasEffect(style)
    if (!active) return false
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    if (weatherRenderPath(Build.VERSION.SDK_INT, targetView.isHardwareAccelerated, true) == WeatherRenderPath.Canvas) {
        return true
    }

    val currentStyle: S by rememberUpdatedState(newValue = style)
    var fallback by remember(targetView) { mutableStateOf(false) }
    val timeHolder: WeatherTimeHolder = remember(targetView) { WeatherTimeHolder() }

    DisposableEffect(targetView) {
        onDispose {
            targetView.clearWeatherRenderEffect()
        }
    }

    LaunchedEffect(targetView) {
        val shader = try {
            loadShader(targetView.context.assets)
        } catch (_: RuntimeException) {
            null
        } catch (_: LinkageError) {
            null
        }
        if (weatherRenderPath(Build.VERSION.SDK_INT, targetView.isHardwareAccelerated, shader != null) == WeatherRenderPath.Canvas || shader == null) {
            targetView.clearWeatherRenderEffect()
            fallback = true
            return@LaunchedEffect
        }
        val motionScale: MotionDurationScale? = currentCoroutineContext()[MotionDurationScale]

        try {
            snapshotFlow { motionScale?.scaleFactor != 0f }.collectLatest { motionEnabled ->
                if (!motionEnabled) {
                    targetView.clearWeatherRenderEffect()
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
                        } else if (!targetView.isHardwareAccelerated) {
                            throw IllegalStateException("Weather view is no longer hardware accelerated")
                        } else {
                            targetView.clearWeatherRenderEffect()
                        }
                    }
                }
            }
        } catch (_: RuntimeException) {
            // Cancellation is not a shader failure.
            if (!currentCoroutineContext().isActive) return@LaunchedEffect
            targetView.clearWeatherRenderEffect()
            fallback = true
        } catch (_: LinkageError) {
            targetView.clearWeatherRenderEffect()
            fallback = true
        } finally {
            targetView.clearWeatherRenderEffect()
        }
    }
    return fallback
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun View.clearWeatherRenderEffect() {
    try {
        setRenderEffect(null)
    } catch (_: RuntimeException) {
        // A view that rejects render effects may also reject clearing one.
    } catch (_: LinkageError) {
        // The runtime shader path is unavailable on this device.
    }
}

private class WeatherTimeHolder {
    var elapsedSeconds: Float = 0f
}
