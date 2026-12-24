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

/** Limits and timings of the article app bar's compact title and reading progress line. */
internal object ArticleTopBarConstants {
    /** The widest a brand may be, as a multiple of its height. */
    const val MAX_BRAND_RATIO: Float = 4f

    /** How long the compact title and the progress line take to appear, before the shell's animation speed. */
    const val ENTER_MILLIS: Int = 220

    /** How long they take to leave, before the shell's animation speed. */
    const val EXIT_MILLIS: Int = 120
}
