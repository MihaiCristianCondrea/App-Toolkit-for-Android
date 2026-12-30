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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Stable

/**
 * How much of the app bar title beside the navigation shows. One destination's title hands its
 * width to the next, so a longer title uncovers from where the shorter one ended, and a longer one
 * on its way out closes down to the shorter one.
 */
@Stable
class BesideNavigationTitleMotion {
    private val width = Animatable(initialValue = 0f)

    /** The width shown right now, in pixels. Zero until a title has been laid out. */
    val shownWidth: Float
        get() = width.value

    val isMoving: Boolean
        get() = width.isRunning

    /** Shows [target] pixels: gradually while one title replaces another, at once otherwise. */
    suspend fun show(target: Float, replacing: Boolean) {
        if (replacing && width.value > 0f) {
            width.animateTo(target, spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = 1f))
        } else {
            width.snapTo(target)
        }
    }
}
