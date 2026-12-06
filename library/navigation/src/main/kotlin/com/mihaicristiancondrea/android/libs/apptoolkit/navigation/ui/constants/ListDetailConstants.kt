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

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The list-detail scene's pane widths and the shape of a detail under a back gesture. */
internal object ListDetailConstants {
    /** Where the separator rests at first, as the list's share of the width. */
    const val DEFAULT_LIST_FRACTION: Float = 0.38f

    /** The narrowest share of the width the list can be dragged to. */
    const val MIN_FRACTION: Float = 0.25f

    /** The widest share of the width the separator can rest at while a detail is open. */
    const val MAX_RESTING_FRACTION: Float = 0.6f

    /** Past this share of the width, letting go of the separator closes the detail. */
    const val POP_FRACTION: Float = 0.8f

    /** How small the detail gets under a back gesture from its own side, as a closing window does. */
    const val DETAIL_BACK_SCALE: Float = 0.9f

    /** How far the detail leans toward the list under that gesture. */
    val DETAIL_BACK_LEAN: Dp = 24.dp

    /** The corners the shrinking detail takes. */
    val DETAIL_BACK_CORNER: Dp = 24.dp

    /** The width of the handle between the panes. */
    val SEPARATOR_WIDTH: Dp = 24.dp
}
