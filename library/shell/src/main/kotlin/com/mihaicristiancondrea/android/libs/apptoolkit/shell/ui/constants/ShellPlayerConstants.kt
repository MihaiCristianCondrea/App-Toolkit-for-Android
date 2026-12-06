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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.constants

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Sizes and gesture limits of the docked player. */
internal object ShellPlayerConstants {
    /** Height of the collapsed player pill. */
    val MINI_PLAYER_HEIGHT: Dp = 64.dp

    /** Space the content keeps free at its bottom while the mini player is docked over it. */
    val MINI_PLAYER_RESERVE: Dp = MINI_PLAYER_HEIGHT + 16.dp

    /** How far below its dock the player starts as it enters. */
    val PLAYER_ENTRANCE_RISE: Dp = 96.dp

    /** Speed, per second, above which a release counts as a fling. */
    val FLING_VELOCITY: Dp = 600.dp

    /** How far the collapsed pill is dragged down before release dismisses it. */
    val DISMISS_DRAG_THRESHOLD: Dp = 48.dp

    /** How far a downward fling must travel to dismiss the collapsed pill. */
    val MIN_DISMISS_FLING_DISTANCE: Dp = 12.dp

    /** The drag distance over which a dismissal fades and moves the pill fully. */
    val DISMISS_TRAVEL: Dp = MINI_PLAYER_HEIGHT + 24.dp

    /** The share of the drag the pill follows while being dismissed. */
    const val DISMISS_DRAG_TRANSLATION_FACTOR: Float = 0.6f

    /** How much of its opacity the pill loses at the end of the dismissal drag. */
    const val DISMISS_MAX_FADE: Float = 0.75f
}
