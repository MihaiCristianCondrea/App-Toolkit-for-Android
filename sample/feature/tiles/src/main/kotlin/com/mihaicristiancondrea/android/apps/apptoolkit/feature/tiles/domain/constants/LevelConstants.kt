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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.constants

/** When the Bubble Level calls a side level, and when the phone stands on an edge. */
internal object LevelConstants {
    /** Up to this tilt, in degrees, a side turns level. */
    const val LEVEL_DEGREES: Float = 0.5f

    /** A level side stays level up to this tilt, so it does not flicker at the limit. */
    const val STAY_LEVEL_DEGREES: Float = 0.6f

    /** The phone stands from this lean out of the upright, in degrees. */
    const val STAND_DEGREES: Float = 40f

    /** A standing phone lies down again from this lean, in degrees. */
    const val STAY_STANDING_DEGREES: Float = 50f

    /** The edges of a phone are a quarter turn apart, in degrees. */
    const val QUARTER_TURN: Float = 90f

    /** Below this pull along the screen, it is not clear which side of the screen is down. */
    const val MINIMUM_PULL: Float = 0.1f
}
