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

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.unit.LayoutDirection

/**
 * What an element looks like on its way in with `animateVisibility`. [EntranceStyle] holds the ones
 * App Toolkit draws. An app can draw its own and use it wherever an [EntranceStyle] goes, for the
 * whole app or for one element:
 *
 * ```kotlin
 * val FromTheEnd = EntranceAnimation { progress, layoutDirection ->
 *     val start = if (layoutDirection == LayoutDirection.Rtl) (-48).dp else 48.dp
 *     translationX = (1f - progress) * start.toPx()
 * }
 *
 * appToolkitDefaults { shell { entranceStyle = FromTheEnd } }
 * ```
 *
 * It only draws. When an element enters, after which others and how fast stay as they are, and the
 * element still appears at once when animations are turned off system-wide. Keep it in a property,
 * so every element shares one.
 */
@Stable
fun interface EntranceAnimation {
    /**
     * Sets the layer of an element that is [progress] of the way in: 0 while it is hidden and 1 in
     * its place, where it must look as it does without an entrance. The spring behind it can take it
     * a little past 1 before it settles. The element already fades in; set `alpha` for another fade.
     *
     * @param layoutDirection Which side the element's start is on, for a movement to the side.
     */
    fun GraphicsLayerScope.animate(progress: Float, layoutDirection: LayoutDirection)
}
