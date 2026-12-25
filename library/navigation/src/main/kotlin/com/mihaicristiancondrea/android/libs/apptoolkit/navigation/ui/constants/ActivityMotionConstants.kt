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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.constants

import android.graphics.Path
import android.view.animation.PathInterpolator
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.styles.motion.ActivityTransitions
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.styles.motion.CrossActivityBackMotion

/**
 * The system's activity motion values, the one source for [ActivityTransitions] and
 * [CrossActivityBackMotion]. See `CrossActivityBackAnimation` in AOSP.
 */
internal object ActivityMotionConstants {
    /** `MAX_SCALE`: how small the closing page gets. */
    const val MINIMUM_SCALE: Float = 0.90f

    /** `POST_COMMIT_DURATION` of the default cross-activity animation. */
    const val DURATION_MILLIS: Int = 450
    const val FADE_MILLIS: Int = 120
    const val CLOSING_FADE_MILLIS: Int = DURATION_MILLIS / 5

    /** `MAX_SCRIM_ALPHA_LIGHT` and `MAX_SCRIM_ALPHA_DARK`: the scrim under the closing page. */
    const val SCRIM_ALPHA_LIGHT: Float = 0.2f
    const val SCRIM_ALPHA_DARK: Float = 0.8f

    /**
     * How strong the scrim grows over a page that stays in place beside the navigation. Lighter
     * than Android's in the dark theme, where it would cut the page off from the navigation.
     */
    const val IN_PLACE_SCRIM_ALPHA_DARK: Float = 0.5f

    /** `SPRING_SCALE`, `MAX_FLING_VELOCITY` and `DEFAULT_FLING_VELOCITY` of the post-commit spring. */
    const val SPRING_SCALE: Float = 100f
    const val MAX_FLING_VELOCITY: Float = 1000f
    const val DEFAULT_FLING_VELOCITY: Float = 120f

    /** How long the finished motion waits for the display to remove the closing scene. */
    const val CLOSING_SCENE_GRACE_MILLIS: Long = 1_000L

    /** `Interpolators.BACK_GESTURE`, a `PathInterpolator(0.1, 0.1, 0, 1)`. */
    val BACK_GESTURE: Easing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)

    /** Android's `fast_out_extra_slow_in`, the emphasized curve activity transitions use. */
    val EMPHASIZED: Easing = run {
        val interpolator = PathInterpolator(
            Path().apply {
                moveTo(0f, 0f)
                cubicTo(0.05f, 0f, 0.133333f, 0.06f, 0.166666f, 0.4f)
                cubicTo(0.208333f, 0.82f, 0.25f, 1f, 1f, 1f)
            },
        )
        Easing { fraction -> interpolator.getInterpolation(fraction) }
    }
}
