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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.styles.motion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.constants.ShellMotionConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.TabTransitionStyle
import kotlin.math.roundToInt

/**
 * Plays the transitions between tabs in the style the app chose, scaled by the developer options'
 * animation speed.
 */
@Immutable
class TabTransitions internal constructor(
    private val style: TabTransitionStyle,
    private val durationScale: Float,
    /** 1 in left-to-right layouts, -1 in right-to-left ones. */
    private val direction: Int = 1,
) {

    /** @param forward Whether the new tab sits after the old one in the navigation bar. */
    fun between(forward: Boolean): ContentTransform = when (style) {
        TabTransitionStyle.Directional -> {
            val sign = if (forward) direction else -direction
            val enter = slideInHorizontally(tween(duration(260), easing = FastOutSlowInEasing)) { width ->
                sign * width / 5
            } + fadeIn(tween(duration(220)))
            val exit = slideOutHorizontally(tween(duration(260), easing = FastOutSlowInEasing)) { width ->
                -sign * width / 8
            } + fadeOut(tween(duration(220)))
            enter togetherWith exit
        }

        TabTransitionStyle.FadeThrough -> fadeThrough(::duration)

        TabTransitionStyle.Fade -> crossFade(::duration)

        TabTransitionStyle.None -> EnterTransition.None togetherWith ExitTransition.None
    }

    /**
     * One destination replacing another in the same place, with nothing moving. Beside a rail or a
     * permanent drawer, the shell uses it between the tabs and the page the navigation opened, so
     * the app bar over them seems to stay where it is, whatever [TabTransitionStyle] the tabs use.
     *
     * Only the destination on top fades, over one that stays opaque: going forward the new one
     * fades in over the old, which holds until it has; going [back] the old one fades out over the
     * new, drawn in full under it. A fade through, the old fading out before the new fades in,
     * showed the display's backdrop between the two, a grey flash, and a destination slow to
     * compose held the old one and then swapped it at once.
     *
     * The old content is kept whole until the new one covers it: a fade out of one frame, after the
     * fade in.
     */
    fun inPlace(back: Boolean = false): ContentTransform = if (back) {
        EnterTransition.None togetherWith fadeOut(tween(duration(ShellMotionConstants.TAB_IN_PLACE_MILLIS)))
    } else {
        fadeIn(tween(duration(ShellMotionConstants.TAB_IN_PLACE_MILLIS))) togetherWith
            fadeOut(tween(durationMillis = 1, delayMillis = duration(ShellMotionConstants.TAB_IN_PLACE_MILLIS)))
    }

    private fun duration(millis: Int): Int = (millis * durationScale).roundToInt()
}
