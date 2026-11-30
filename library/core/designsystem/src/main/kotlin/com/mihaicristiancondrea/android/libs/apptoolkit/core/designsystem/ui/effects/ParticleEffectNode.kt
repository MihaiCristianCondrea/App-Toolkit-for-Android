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


package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects

import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

/**
 * Draws a [ParticleSimulation] over its element's content, shared by `snowfall` and `rainfall`.
 *
 * Only the draw phase runs per frame: the frame loop follows the composition's frame clock, so it
 * stops while the window is in the background, and it only runs while the effect is enabled and
 * has particles to move. Nothing recomposes or re-measures while particles fall, and the effect
 * takes no input.
 *
 * @param createSimulation Builds the simulation for a style, again whenever the style changes.
 */
internal class ParticleEffectNode<S : Any>(
    private var style: S,
    private var enabled: Boolean,
    private val createSimulation: (S) -> ParticleSimulation,
) : Modifier.Node(), DrawModifierNode, LayoutAwareModifierNode {

    private var simulation: ParticleSimulation = createSimulation(style)
    private var size: IntSize = IntSize.Zero
    private var frameLoop: Job? = null
    private var motionScale: MotionDurationScale? = null

    override val shouldAutoInvalidate: Boolean = false

    override fun onAttach() {
        motionScale = coroutineScope.coroutineContext[MotionDurationScale]
        startIfNeeded()
    }

    override fun onDetach() {
        stop()
        motionScale = null
    }

    fun update(style: S, enabled: Boolean) {
        if (style != this.style) {
            this.style = style
            simulation = createSimulation(style)
            resizeSimulation()
        }
        if (enabled != this.enabled) {
            this.enabled = enabled
            if (enabled) startIfNeeded() else stop()
        }
        invalidateDraw()
    }

    override fun onRemeasured(size: IntSize) {
        if (size == this.size) return
        this.size = size
        resizeSimulation()
    }

    override fun onDensityChange() {
        resizeSimulation()
        invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (enabled && motionScale?.scaleFactor != 0f) simulation.draw(scope = this)
    }

    private fun resizeSimulation() {
        if (!isAttached) return
        simulation.resize(
            widthPx = size.width,
            heightPx = size.height,
            pxPerDp = requireDensity().density,
        )
        // An empty surface, or a style with no particles, needs no frames.
        if (simulation.particleCount > 0) startIfNeeded() else stop()
    }

    private fun startIfNeeded() {
        if (!enabled || !isAttached || simulation.particleCount == 0 || frameLoop?.isActive == true) return
        frameLoop = coroutineScope.launch {
            snapshotFlow { motionScale?.scaleFactor != 0f }.collectLatest { motionEnabled ->
                invalidateDraw()
                if (motionEnabled) runFrames()
            }
        }
    }

    private suspend fun runFrames() {
        var lastFrameNanos = -1L
        while (coroutineContext.isActive) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos >= 0) {
                    simulation.advance(elapsedMillis = (frameNanos - lastFrameNanos) / NANOS_PER_MILLI)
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

    private companion object {
        const val NANOS_PER_MILLI: Float = 1_000_000f
    }
}
