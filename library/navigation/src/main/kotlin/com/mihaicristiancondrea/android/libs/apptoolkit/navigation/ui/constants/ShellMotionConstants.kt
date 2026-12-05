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



/** Timings and values of the transitions the shell's display and tabs play. */
internal object ShellMotionConstants {
    /** Close enough to opaque to be invisible, far enough from it to make a transition of it. */
    const val HELD_ALPHA: Float = 0.999f

    /** The display outlasts the back motion by a frame or two, so no page leaves before it has arrived. */
    const val HOLD_MARGIN_MILLIS: Int = 50

    /** How long a destination takes to fade in or out in place. */
    const val TAB_IN_PLACE_MILLIS: Int = 220
}
