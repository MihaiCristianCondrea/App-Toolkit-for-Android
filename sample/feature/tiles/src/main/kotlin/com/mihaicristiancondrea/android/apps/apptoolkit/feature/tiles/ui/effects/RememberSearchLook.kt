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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ToolSearchConstants

/**
 * Where the magnifying glass is, from -1 over the tool before the empty place to 1 over the one after
 * it. It rests at 0, looks at both, and rests again. With the system's animations off it stays at 0.
 */
@Composable
internal fun rememberSearchLook(): State<Float> {
    val glide = remember { CubicBezierEasing(0.3f, 0f, 0.1f, 1f) }
    return rememberInfiniteTransition(label = "SearchLook").animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = ToolSearchConstants.LOOK_DURATION_MILLIS
                0f atFraction 0.2f using glide
                -1f atFraction 0.34f
                -1f atFraction 0.48f using glide
                1f atFraction 0.64f
                1f atFraction 0.78f using glide
                0f atFraction 0.92f
            },
            initialStartOffset = StartOffset(ToolSearchConstants.LOOK_DELAY_MILLIS),
        ),
        label = "SearchLook",
    )
}
