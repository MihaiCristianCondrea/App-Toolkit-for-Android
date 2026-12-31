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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models

import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.EntranceConstants

/** The entrances App Toolkit draws for `animateVisibility`. An app's own is an [EntranceAnimation]. */
enum class EntranceStyle : EntranceAnimation {
    /** It fades in while rising into place. */
    Slide {
        override fun GraphicsLayerScope.animate(progress: Float, layoutDirection: LayoutDirection) {
            translationY = (1f - progress) * 32.dp.toPx()
            growFrom(scale = EntranceConstants.SLIDE_INITIAL_SCALE, progress = progress)
        }
    },

    /** It fades in while growing into place from slightly smaller. */
    Scale {
        override fun GraphicsLayerScope.animate(progress: Float, layoutDirection: LayoutDirection) {
            growFrom(scale = EntranceConstants.SCALE_INITIAL_SCALE, progress = progress)
        }
    },

    /** It only fades in. */
    Fade {
        override fun GraphicsLayerScope.animate(progress: Float, layoutDirection: LayoutDirection) = Unit
    },

    /** It appears at once. */
    None {
        override fun GraphicsLayerScope.animate(progress: Float, layoutDirection: LayoutDirection) = Unit
    },
}

private fun GraphicsLayerScope.growFrom(scale: Float, progress: Float) {
    scaleX = scale + (1f - scale) * progress
    scaleY = scaleX
}
