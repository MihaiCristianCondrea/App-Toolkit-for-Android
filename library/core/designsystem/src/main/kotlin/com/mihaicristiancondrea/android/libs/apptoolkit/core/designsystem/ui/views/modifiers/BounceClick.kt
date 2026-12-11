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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.compositions.LocalBouncyAnimationsEnabled

/** Applies the design system's optional press-scale feedback. */
@Composable
fun Modifier.bounceClick(animationEnabled: Boolean = true): Modifier {
    val globallyEnabled = LocalBouncyAnimationsEnabled.current
    if (!animationEnabled || !globallyEnabled) return this

    val pressed = remember { mutableStateOf(value = false) }
    val scaleState = animateFloatAsState(
        targetValue = if (pressed.value) 0.96f else 1f,
        // A press answers at once, at the app's tempo.
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "Button Press Scale Animation",
    )

    return graphicsLayer {
        val scale = scaleState.value
        scaleX = scale
        scaleY = scale
    }.pointerInput(key1 = Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            pressed.value = true
            waitForUpOrCancellation()
            pressed.value = false
        }
    }
}
