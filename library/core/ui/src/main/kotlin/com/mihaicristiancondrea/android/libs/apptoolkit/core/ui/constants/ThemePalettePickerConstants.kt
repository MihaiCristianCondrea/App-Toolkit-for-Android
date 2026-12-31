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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** Selection and contrast values of the palette picker. */
internal object ThemePalettePickerConstants {
    const val DARK_SURFACE_LUMINANCE: Float = 0.5f

    /** The tab titles, in page order. */
    val TAB_TITLES: ImmutableList<Int> = persistentListOf(R.string.wallpaper_colors, R.string.other_colors)

    /** The selection index of a row that has nothing selected. */
    const val NO_SELECTION: Int = -1
}
