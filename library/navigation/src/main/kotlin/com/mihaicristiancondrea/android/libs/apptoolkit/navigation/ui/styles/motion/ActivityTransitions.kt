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
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.constants.ActivityMotionConstants
import kotlin.math.roundToInt

/**
 * The transitions Android plays between activities, rebuilt for destinations that are not
 * activities.
 *
 * Opening slides the new page in from the end edge over the old one. Closing without a gesture
 * plays the post-commit phase of the system's cross-activity back animation on its own. Closing
 * with a gesture is [CrossActivityBackMotion], which `ShellNavDisplay` drives.
 */
@Immutable
internal class ActivityTransitions internal constructor(
    private val enteringOffsetPx: Int,
    private val displayMarginPx: Int,
    private val durationScale: Float,
    /** 1 in left-to-right layouts, -1 in right-to-left ones, where every slide is mirrored. */
    private val direction: Int = 1,
) {

    /** Navigating forward. */
    fun open(): ContentTransform {
        val enter = slideInHorizontally(motion()) { width -> direction * width / 4 } + fadeIn(fade())
        val exit = slideOutHorizontally(motion()) { width -> -direction * width / 12 } + fadeOut(fade())
        return enter togetherWith exit
    }

    /**
     * Back that did not come from a gesture: an app bar button, a key, or three-button navigation.
     * This is the post-commit half of the system animation on its own.
     */
    fun close(): ContentTransform {
        val enter = slideInHorizontally(motion()) { -direction * enteringOffsetPx } +
            scaleIn(motion(), initialScale = ActivityMotionConstants.MINIMUM_SCALE)
        val exit = slideOutHorizontally(motion()) { width -> direction * (drift(width) + enteringOffsetPx) } +
            scaleOut(motion(), targetScale = ActivityMotionConstants.MINIMUM_SCALE) +
            fadeOut(tween(duration(ActivityMotionConstants.CLOSING_FADE_MILLIS), easing = ActivityMotionConstants.EMPHASIZED))
        return enter togetherWith exit
    }

    /** How far a page shrunk to the minimum scale moves to rest against an edge, less the margin. */
    private fun drift(width: Int): Int =
        ((width * (1f - ActivityMotionConstants.MINIMUM_SCALE) / 2f).roundToInt() - displayMarginPx).coerceAtLeast(0)

    private fun <T> motion(): FiniteAnimationSpec<T> =
        tween(duration(ActivityMotionConstants.DURATION_MILLIS), easing = ActivityMotionConstants.EMPHASIZED)

    private fun <T> fade(): FiniteAnimationSpec<T> =
        tween(duration(ActivityMotionConstants.FADE_MILLIS), easing = ActivityMotionConstants.EMPHASIZED)

    private fun duration(millis: Int): Int = (millis * durationScale).roundToInt()
}
