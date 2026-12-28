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
import androidx.annotation.RequiresApi
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.WeatherEffectsConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.extensions.motionEnabled
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Draw modifier node shared by AOSP weather effects (`Modifier.rainfall` and `Modifier.snowfall`).
 *
 * Runs the bundled AOSP Android 17 AGSL shader on Android 13 and later via
 * [GraphicsLayer.renderEffect] on hardware canvases. Otherwise draws the Canvas simulation.
 */
internal class AospWeatherRenderNode<S : Any>(
    private var style: S,
    private var enabled: Boolean,
    private val hasEffect: (S) -> Boolean,
    private val timeSpeed: (S) -> Float,
    private val fallbackSpeed: (S) -> Float,
    private val createFallback: (style: S, darkSurface: Boolean) -> ParticleSimulation,
    private var fallbackOnly: Boolean,
    private var darkSurface: Boolean,
    private val loadShader: (AssetManager) -> RuntimeShader?,
    private val updateUniforms: RuntimeShader.(
        widthPx: Float,
        heightPx: Float,
        density: Float,
        timeSeconds: Float,
        style: S,
    ) -> Unit,
) : Modifier.Node(),
    DrawModifierNode,
    LayoutAwareModifierNode,
    CompositionLocalConsumerModifierNode {

    private var measuredSize: IntSize = IntSize.Zero
    private var frameLoop: Job? = null
    private var motionScale: MotionDurationScale? = null
    private var elapsedSeconds: Float = 0f

    private var graphicsLayer: GraphicsLayer? = null
    private var weatherShader: RuntimeShader? = null
    private var shaderAttempted: Boolean = false
    private var fallback: ParticleSimulation? = null

    override val shouldAutoInvalidate: Boolean = false

    override fun onAttach() {
        motionScale = coroutineScope.coroutineContext[MotionDurationScale]
        startIfNeeded()
    }

    override fun onDetach() {
        stop()
        releaseGraphicsLayer()
        motionScale = null
        weatherShader = null
        shaderAttempted = false
        fallback = null
    }

    fun update(style: S, enabled: Boolean, fallbackOnly: Boolean, darkSurface: Boolean) {
        this.fallbackOnly = fallbackOnly
        if (style != this.style || darkSurface != this.darkSurface) {
            this.style = style
            this.darkSurface = darkSurface
            fallback = null
        }
        if (enabled != this.enabled) {
            this.enabled = enabled
        }
        if (shouldAnimate()) startIfNeeded() else stop()
        invalidateDraw()
    }

    override fun onRemeasured(size: IntSize) {
        if (size == measuredSize) return
        measuredSize = size
        if (shouldAnimate()) startIfNeeded() else stop()
    }

    override fun onDensityChange() {
        invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        val skipEffect: Boolean =
            !enabled ||
                !hasEffect(style) ||
                (motionScale?.scaleFactor == 0f) ||
                (size.width <= 0f) ||
                (size.height <= 0f)
        if (skipEffect) {
            drawContent()
            return
        }

        val path = weatherRenderPath(
            sdkInt = Build.VERSION.SDK_INT,
            hardwareAccelerated = drawContext.canvas.nativeCanvas.isHardwareAccelerated,
            shaderAvailable = !fallbackOnly && (!shaderAttempted || weatherShader != null),
        )
        if (path == WeatherRenderPath.Shader && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (drawHardwareEffect()) {
                fallback = null
                return
            }
            weatherShader = null
            shaderAttempted = true
            releaseGraphicsLayer()
        }

        drawContent()
        val simulation = fallback ?: createFallback(style, darkSurface).also { fallback = it }
        simulation.resize(
            widthPx = size.width.roundToInt(),
            heightPx = size.height.roundToInt(),
            pxPerDp = density,
        )
        simulation.draw(this)
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun ContentDrawScope.drawHardwareEffect(): Boolean {
        val layer = try {
            val shader = obtainWeatherShader() ?: return false
            val graphicsLayer = obtainGraphicsLayer() ?: return false
            shader.updateUniforms(size.width, size.height, density, elapsedSeconds, style)
            graphicsLayer.renderEffect = RenderEffect.createRuntimeShaderEffect(
                shader,
                WeatherEffectsConstants.AOSP_WEATHER_BACKGROUND_UNIFORM,
            ).asComposeRenderEffect()
            graphicsLayer
        } catch (_: RuntimeException) {
            return false
        } catch (_: LinkageError) {
            return false
        }

        val layerSize = IntSize(
            width = size.width.roundToInt().coerceAtLeast(1),
            height = size.height.roundToInt().coerceAtLeast(1),
        )
        layer.record(size = layerSize) {
            this@drawHardwareEffect.drawContent()
        }
        return try {
            drawLayer(graphicsLayer = layer)
            true
        } catch (_: RuntimeException) {
            false
        } catch (_: LinkageError) {
            false
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun obtainWeatherShader(): RuntimeShader? {
        if (!shaderAttempted && isAttached) {
            shaderAttempted = true
            weatherShader = loadShader(currentValueOf(LocalContext).assets)
        }
        return weatherShader
    }

    private fun obtainGraphicsLayer(): GraphicsLayer? {
        if (!isAttached) return null
        return graphicsLayer ?: requireGraphicsContext().createGraphicsLayer().also {
            graphicsLayer = it
        }
    }

    private fun releaseGraphicsLayer() {
        val existing: GraphicsLayer = graphicsLayer ?: return
        graphicsLayer = null
        if (isAttached) {
            requireGraphicsContext().releaseGraphicsLayer(existing)
        }
    }

    private fun shouldAnimate(): Boolean =
        enabled &&
            isAttached &&
            hasEffect(style) &&
            measuredSize.width > 0 &&
            measuredSize.height > 0

    private fun startIfNeeded() {
        if (!shouldAnimate() || frameLoop?.isActive == true) return
        frameLoop = coroutineScope.launch {
            motionScale.motionEnabled().collectLatest { motionEnabled ->
                invalidateDraw()
                if (motionEnabled) runFrames()
            }
        }
    }

    private suspend fun runFrames() {
        var lastFrameNanos = -1L
        while (currentCoroutineContext().isActive) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos >= 0L) {
                    val deltaNanos = frameNanos - lastFrameNanos
                    fallback?.advance(elapsedMillis = deltaNanos / 1_000_000f * fallbackSpeed(style))
                    elapsedSeconds = advanceAospWeatherTimeSeconds(
                        currentSeconds = elapsedSeconds,
                        deltaNanos = deltaNanos,
                        speed = timeSpeed(style),
                    )
                }
                lastFrameNanos = frameNanos
            }
            invalidateDraw()
        }
    }

    private fun stop() {
        frameLoop?.cancel()
        frameLoop = null
    }
}
