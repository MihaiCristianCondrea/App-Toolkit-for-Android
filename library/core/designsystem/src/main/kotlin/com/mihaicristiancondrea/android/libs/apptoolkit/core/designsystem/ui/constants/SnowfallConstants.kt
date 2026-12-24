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

import kotlin.math.PI

/** Tuning of the software snow used where the runtime shader is unavailable. */
internal object SnowfallConstants {
    /** About 70 flakes on a phone-sized screen at the default density. */
    const val FLAKES_PER_SQUARE_DP: Float = 0.00055f

    const val MIN_FALL_DP_PER_SECOND: Float = 28f

    const val FALL_RANGE_DP_PER_SECOND: Float = 52f

    const val WIND_DP_PER_SECOND: Float = 40f

    const val MIN_SWAY_DP: Float = 4f

    const val SWAY_RANGE_DP: Float = 14f

    const val MIN_SWAY_HZ: Float = 0.05f

    const val SWAY_RANGE_HZ: Float = 0.15f

    const val MAX_ROTATION_DEGREES_PER_MS: Float = 0.06f

    const val MIXED_CRYSTAL_DEPTH: Float = 0.7f

    const val MAX_STEP_MILLIS: Float = 50f

    const val MILLIS_PER_SECOND: Float = 1000f

    const val FULL_TURN_DEGREES: Float = 360f

    const val TWO_PI: Float = (2 * PI).toFloat()
}
