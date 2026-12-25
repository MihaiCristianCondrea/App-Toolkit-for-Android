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

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalBesideNavigationTransitions
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.rememberDeviceCornerShape
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.extensions.withStartCorners
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.styles.motion.CrossActivityBackMotion

/**
 * Places a scene in the rectangle the back motion gives it, clipped to the display's corners as a
 * window is. A scene that is not the closing one also draws the scrim over itself, which is where
 * the system puts it: under the closing window, over everything else.
 *
 * Beside the navigation, the page underneath is left as it is, and the closing page's start corners,
 * square against the navigation, round off as it shrinks away from it. The app bar titles stop
 * growing into one another while the motion plays, so each stays with its own page.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun BackMotionLayer(motion: CrossActivityBackMotion, key: Any, content: @Composable () -> Unit) {
    val corners = rememberDeviceCornerShape()
    val titleTransitions = LocalBesideNavigationTransitions.current.takeIf { motion.phase == CrossActivityBackMotion.Phase.Idle }
    DisposableEffect(motion, key) { onDispose { motion.onSceneGone(key) } }
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (motion.phase == CrossActivityBackMotion.Phase.Idle) return@graphicsLayer
                    val closing = key == motion.closingKey
                    if (motion.besideNavigation && !closing) return@graphicsLayer
                    val rect = if (closing) motion.closingRect() else motion.enteringRect()
                    if (size.width <= 0f) return@graphicsLayer
                    val scale = rect.width / size.width
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = scale
                    scaleY = scale
                    translationX = rect.left
                    translationY = rect.top
                    alpha = if (closing) motion.closingAlpha() else 1f
                    shape = if (motion.besideNavigation) corners.withStartCorners(motion.closingShrink(), size, this) else corners
                    clip = true
                },
        ) {
            CompositionLocalProvider(LocalBesideNavigationTransitions provides titleTransitions, content = content)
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
