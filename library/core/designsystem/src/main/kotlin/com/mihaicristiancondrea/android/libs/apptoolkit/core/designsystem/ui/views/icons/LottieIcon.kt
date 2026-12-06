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

import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.IconPlaybackConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconReplayMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.states.icons.LottieIconPlayback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Composition loading survives replays; progress is read during drawing, not by the parent UI.
 *
 * A [looping] icon ignores [atEnd] and [clickCount] and animates continuously instead:
 * [IconReplayMode.Restart] snaps back and runs forward every cycle,
 * [IconReplayMode.Reverse] travels forward and back. Whether a loop declared with
 * [IconSource.Animated.loop] is running yet is the caller's decision, because it can depend on the
 * interaction the caller owns; see `shouldLoopIcon`.
 */
@Composable
internal fun LottieIcon(
    icon: IconSource.Lottie,
    contentDescription: String?,
    modifier: Modifier,
    atEnd: Boolean,
    tint: Color,
    looping: Boolean,
    clickCount: Int = 0,
) {
    val composition by rememberLottieComposition(spec = LottieCompositionSpec.RawRes(resId = icon.resId))
    val progress = remember(icon) { Animatable(initialValue = if (atEnd && clickCount == 0) 1f else 0f) }
    val playback = remember(icon) { LottieIconPlayback(restingAtEnd = atEnd && clickCount == 0) }

    if (looping) {
        LaunchedEffect(composition, icon) {
            val loaded = composition ?: return@LaunchedEffect
            val cycle = tween<Float>(
                durationMillis = loaded.duration.roundToInt()
                    .coerceAtLeast(minimumValue = IconPlaybackConstants.MIN_LOOP_CYCLE_MILLIS.toInt()),
                easing = LinearEasing,
            )
            // Start interaction-triggered loops from the resting frame so reverse playback can move.
            var forward = progress.value < 1f
            while (true) {
                if (icon.replayMode == IconReplayMode.Restart) {
                    progress.snapTo(targetValue = 0f)
                    progress.animateTo(targetValue = 1f, animationSpec = cycle)
                } else {
                    progress.animateTo(
                        targetValue = if (forward) 1f else 0f,
                        animationSpec = cycle,
                    )
                    forward = !forward
                }
            }
        }
    } else {
        LaunchedEffect(composition, icon, atEnd, clickCount) {
            val loaded = composition ?: return@LaunchedEffect
            val target = playback.target(
                atEnd = atEnd,
                clickCount = clickCount,
                mode = icon.replayMode,
            )
            if (target.restart) progress.snapTo(targetValue = 0f)
            progress.animateTo(
                targetValue = target.progress,
                animationSpec = tween(
                    durationMillis = (loaded.duration * abs(target.progress - progress.value)).roundToInt(),
                    easing = LinearEasing,
                ),
            )
        }
    }

    val properties = if (icon.tintable && tint != Color.Unspecified) {
        val filter = remember(tint) { PorterDuffColorFilter(tint.toArgb(), PorterDuff.Mode.SRC_IN) }
        rememberLottieDynamicProperties(
            rememberLottieDynamicProperty(
                property = LottieProperty.COLOR_FILTER,
                value = filter,
                keyPath = arrayOf("**"),
            ),
        )
    } else null
    val semantics = if (contentDescription != null) Modifier.semantics {
        this.contentDescription = contentDescription
        role = Role.Image
    } else Modifier

    LottieAnimation(
        composition = composition,
        progress = { progress.value },
        modifier = modifier.size(size = MaterialTheme.size.medium).then(semantics),
        dynamicProperties = properties,
    )
}
