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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants

import kotlin.math.PI

/** Values, timings and geometry of the rolling die. */
internal object DiceRollToolConstants {
    /** The lowest face value. */
    const val MIN_DICE_VALUE: Int = 1

    /** The highest face value. */
    const val MAX_DICE_VALUE: Int = 6

    /** How long one roll spins. */
    const val ROLL_DURATION_MILLIS: Int = 960

    /** One full turn, in degrees. */
    const val FULL_ROTATION_DEGREES: Float = 360f

    /** The viewer's distance from the die's center, in units of the die's half size. */
    const val CAMERA_DISTANCE: Float = 3.2f

    /**
     * The die's half size as a share of its box. The die faces the viewer at rest, its face about 58%
     * of its box: the marketing kit's 86 px die in a 150 px stage.
     */
    const val CUBE_HALF_SIZE_FRACTION: Float = 0.2f

    /** The face corner radius as a share of the die's half size. */
    const val CORNER_RADIUS_FRACTION: Float = 0.4f

    /** A pip's radius in the face's own coordinates. */
    const val PIP_RADIUS: Float = 0.085f

    /** How many segments approximate a pip's circle. */
    const val PIP_SEGMENT_COUNT: Int = 18

    /** One full turn, in radians. */
    const val FULL_CIRCLE_RADIANS: Double = PI * 2.0
}
