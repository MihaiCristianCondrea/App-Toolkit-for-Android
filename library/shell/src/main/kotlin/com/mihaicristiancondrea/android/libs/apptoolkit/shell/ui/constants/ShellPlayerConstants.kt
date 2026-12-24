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

/** How the docked player follows a dismissal drag. */
internal object ShellPlayerConstants {
    /** The share of the drag the pill follows while being dismissed. */
    const val DISMISS_DRAG_TRANSLATION_FACTOR: Float = 0.6f

    /** How much of its opacity the pill loses at the end of the dismissal drag. */
    const val DISMISS_MAX_FADE: Float = 0.75f
}
