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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers.toSelectionBadgeColor
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/**
 * A round preview of a palette: [primary] across the top half, [secondary] and [tertiary] sharing
 * the bottom.
 *
 * The mosaic is drawn by one cached drawing node (three rectangles clipped to a cached circle)
 * rather than a column and row of colored boxes, so a row of swatches adds one node each instead
 * of eight.
 *
 * The selection check is drawn in [primary] on a disc of the same hue, darkened or lightened,
 * whichever stands further from [primary]. Both come from the swatch rather than the app's theme:
 * the selected swatch shows the palette the app is drawn in, and on dark schemes the theme's
 * `onPrimaryContainer` sat so close to the swatch's primary that the check disappeared.
 */
@Composable
fun MaterialYouCircleSwatch(
    primary: Color,
    secondary: Color,
    tertiary: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    indicatorFraction: Float = 0.58f,
) {
    val progress = animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "swatchSelectionProgress",
    )

    Box(
        modifier = modifier.drawWithCache {
            val circle = Path().apply {
                addOval(oval = Rect(offset = Offset.Zero, size = size))
            }
            val half = size.height / 2f
            onDrawBehind {
                clipPath(path = circle) {
                    drawRect(
                        color = primary,
                        size = Size(width = size.width, height = half),
                    )
                    drawRect(
                        color = secondary,
                        topLeft = Offset(x = 0f, y = half),
                        size = Size(width = size.width / 2f, height = half),
                    )
                    drawRect(
                        color = tertiary,
                        topLeft = Offset(x = size.width / 2f, y = half),
                        size = Size(width = size.width / 2f, height = half),
                    )
                }
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        val badgeColor: Color = remember(primary) { primary.toSelectionBadgeColor() }
        Box(
            modifier = Modifier
                .fillMaxSize(fraction = indicatorFraction)
                .graphicsLayer {
                    // Read in the draw phase, so the selection spring never recomposes the swatch.
                    val value = progress.value
                    alpha = value.coerceIn(0f, 1f)
                    val scale = 0.8f + 0.2f * value
                    scaleX = scale
                    scaleY = scale
                }
                .drawWithCache { onDrawBehind { drawCircle(color = badgeColor) } }
                .padding(all = MaterialTheme.spacing.extraSmall),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.fillMaxSize(fraction = 0.7f),
            )
        }
    }
}
