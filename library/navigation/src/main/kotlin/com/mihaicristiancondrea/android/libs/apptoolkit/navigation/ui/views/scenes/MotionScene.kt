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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.scenes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.styles.motion.CrossActivityBackMotion
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.rememberDeviceCornerShape

/** Wraps every scene [inner] calculates in a layer the back motion can move. */
internal class MotionSceneStrategy<T : Any>(
    private val inner: SceneStrategy<T>,
    private val motion: CrossActivityBackMotion,
) : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? =
        with(inner) { calculateScene(entries) }?.let { MotionScene(it, motion) }
}

/** [scene], drawn inside a [BackMotionLayer]. Equal to another wrapper of an equal scene. */
internal class MotionScene<T : Any>(
    val scene: Scene<T>,
    private val motion: CrossActivityBackMotion,
) : Scene<T> {
    override val key: Any get() = scene.key
    override val entries: List<NavEntry<T>> get() = scene.entries
    override val previousEntries: List<NavEntry<T>> get() = scene.previousEntries
    override val metadata: Map<String, Any> get() = scene.metadata
    override val content: @Composable () -> Unit = { BackMotionLayer(motion, scene.key, scene.content) }

    override fun equals(other: Any?): Boolean = other is MotionScene<*> && other.scene == scene
    override fun hashCode(): Int = scene.hashCode()
}

/**
 * Places a scene in the rectangle the back motion gives it, clipped to the display's corners as a
 * window is. A scene that is not the closing one also draws the scrim over itself, which is where
 * the system puts it: under the closing window, over everything else.
 */
@Composable
private fun BackMotionLayer(motion: CrossActivityBackMotion, key: Any, content: @Composable () -> Unit) {
    val corners = rememberDeviceCornerShape()
    DisposableEffect(motion, key) { onDispose { motion.onSceneGone(key) } }
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (motion.phase == CrossActivityBackMotion.Phase.Idle) return@graphicsLayer
                    val closing = key == motion.closingKey
                    val rect = if (closing) motion.closingRect() else motion.enteringRect()
                    if (size.width <= 0f) return@graphicsLayer
                    val scale = rect.width / size.width
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = scale
                    scaleY = scale
                    translationX = rect.left
                    translationY = rect.top
                    alpha = if (closing) motion.closingAlpha() else 1f
                    shape = corners
                    clip = true
                },
        ) {
            content()
        }
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    if (key == motion.closingKey) return@drawBehind
                    val alpha = motion.scrimAlpha()
                    if (alpha > 0f) drawRect(Color.Black.copy(alpha = alpha))
                },
        )
    }
}
