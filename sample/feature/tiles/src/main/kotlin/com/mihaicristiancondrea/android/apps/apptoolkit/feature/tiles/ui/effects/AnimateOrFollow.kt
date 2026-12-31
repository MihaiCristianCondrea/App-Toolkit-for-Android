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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlin.math.abs
import kotlinx.coroutines.launch

/**
 * Moves a fraction to [target] with [animationSpec], unless it rests and the step is a finger's: a
 * step under 0.03 is followed at once, so what is dragged stays under the finger.
 *
 * @param setup What a finger does not change while it drags. A step that comes with another one is always
 * animated, however small it is.
 */
@Composable
internal fun animateOrFollow(target: Float, animationSpec: AnimationSpec<Float>, setup: Any?): State<Float> {
    val value = remember { Animatable(target) }
    val latest by rememberUpdatedState(target to setup)
    LaunchedEffect(value, animationSpec) {
        var lastSetup = latest.second
        snapshotFlow { latest }.collect { (next, nextSetup) ->
            val follows = nextSetup == lastSetup && !value.isRunning && abs(next - value.value) < 0.03f
            lastSetup = nextSetup
            launch { if (follows) value.snapTo(next) else value.animateTo(next, animationSpec) }
        }
    }
    return value.asState()
}
