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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalPlaceholderProgress
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalPlaceholderVisible

/**
 * Shows every [placeholder] inside [content] while [visible], all sweeping on one shimmer.
 *
 * [content] stays the same when [visible] changes, so it keeps its scroll position and everything
 * else it remembers. Nothing animates while [visible] is false.
 */
@Composable
fun ProvidePlaceholderState(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalPlaceholderVisible provides visible,
        LocalPlaceholderProgress provides if (visible) rememberPlaceholderProgress() else null,
        content = content,
    )
}

/**
 * Replaces an element's visual output with a theme-colored placeholder clipped to [shape] without
 * altering its measurement or placement.
 *
 * When [visible] is false, returns this modifier unchanged. When [visible] is true, accessibility
 * semantics are cleared so screen readers never announce placeholder values.
 */
@Composable
fun Modifier.placeholder(
    visible: Boolean = LocalPlaceholderVisible.current,
    shape: Shape = MaterialTheme.shapes.extraSmall,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    highlight: Boolean = true,
): Modifier {
    if (!visible) return this
    val shimmerColors = listOf(
        MaterialTheme.colorScheme.surfaceContainer,
        MaterialTheme.colorScheme.outlineVariant,
        MaterialTheme.colorScheme.surfaceContainerHighest,
        MaterialTheme.colorScheme.surfaceContainer,
    )
    val progress = if (highlight) LocalPlaceholderProgress.current ?: rememberPlaceholderProgress() else null

    return this
        .clearAndSetSemantics {}
        .drawWithCache {
            val outline = shape.createOutline(size = size, layoutDirection = layoutDirection, density = this)
            val clipPath = Path().apply { addOutline(outline) }
            val brush = if (highlight) {
                Brush.linearGradient(
                    colors = shimmerColors,
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
            } else {
                null
            }
            onDrawWithContent {
                drawOutline(outline = outline, color = color)
                if (brush != null && progress != null) {
                    val width = size.width
                    val startX = (-2f * width) + (4f * width * progress.value)
                    clipPath(clipPath) {
                        translate(left = startX) {
                            drawRect(brush = brush, topLeft = Offset(-startX, 0f), size = size)
                        }
                    }
                }
            }
        }
}

/** The shimmer's sweep from 0 to 1, over and over. */
@Composable
private fun rememberPlaceholderProgress(): State<Float> =
    rememberInfiniteTransition(label = "PlaceholderTransition").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "PlaceholderProgress",
    )
