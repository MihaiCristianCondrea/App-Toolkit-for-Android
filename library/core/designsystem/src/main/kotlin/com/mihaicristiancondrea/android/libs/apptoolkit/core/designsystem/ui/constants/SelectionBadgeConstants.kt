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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants

/** Values for the swatch's selection badge contrast calculation. */
internal object SelectionBadgeConstants {
    /** How far the dark candidate blends toward black. */
    const val DEEP_FRACTION: Float = 0.72f

    /** How far the light candidate blends toward white. */
    const val PALE_FRACTION: Float = 0.8f

    /** The offset WCAG adds to each relative luminance in a contrast ratio. */
    const val CONTRAST_LUMINANCE_OFFSET: Float = 0.05f
}
