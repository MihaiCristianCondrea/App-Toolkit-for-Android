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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons

import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.ToolkitIconPlaybackConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.ToolkitIconReplayMode
import kotlinx.coroutines.delay

/**
 * Plays a [ToolkitIcon.AnimatedVector] over and over for as long as it is composed, one cycle per
 * [AnimatedImageVector.totalDuration].
 *
 * The two replay modes shape the cycle the same way they shape a click:
 * [ToolkitIconReplayMode.Restart] drops the painter between cycles so every cycle runs forward from
 * the first frame, while [ToolkitIconReplayMode.Reverse] keeps one painter and flips its target, so
 * the drawable travels forward and back.
 *
 * A reversing loop picks [restingAtEnd] up as its first frame, so a loop that starts on an
 * interaction travels on from the frame the icon was resting on rather than snapping to the other
 * one. A restarting loop always opens on the first frame, which is the cycle it repeats.
 */
@Composable
internal fun LoopingAnimatedVectorIcon(
    icon: ToolkitIcon.AnimatedVector,
    contentDescription: String?,
    modifier: Modifier,
    restingAtEnd: Boolean,
    tint: Color,
) {
    val image = AnimatedImageVector.animatedVectorResource(id = icon.resId)
    val restarts: Boolean = icon.replayMode == ToolkitIconReplayMode.Restart
    val cycleMillis: Long = image.totalDuration.toLong()
        .coerceAtLeast(minimumValue = ToolkitIconPlaybackConstants.MIN_LOOP_CYCLE_MILLIS)
    var cycle: Int by remember(icon) { mutableIntStateOf(value = 0) }

    key(if (restarts) cycle else 0) {
        var atEnd: Boolean by remember(icon) { mutableStateOf(value = !restarts && restingAtEnd) }

        LaunchedEffect(icon, cycle) {
            // Draw the initial frame before changing the target so the drawable can animate.
            withFrameNanos { }
            atEnd = restarts || !atEnd
            delay(timeMillis = cycleMillis)
            cycle++
        }

        Icon(
            painter = rememberAnimatedVectorPainter(animatedImageVector = image, atEnd = atEnd),
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint,
        )
    }
}
