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

/** Proportions of the wavy divider curve derived from `il_wavy_line`. */
internal object WavyDividerConstants {
    /** `il_wavy_line`: a 15.2-unit half-wave in an 8-unit tall band. */
    const val HALF_WAVE_LENGTH_PER_BREADTH: Float = 15.2f / 8f

    /** A cubic curve with both control points at the same offset peaks at three quarters of it. */
    const val CUBIC_PEAK_PER_CONTROL_OFFSET: Float = 0.75f
}
