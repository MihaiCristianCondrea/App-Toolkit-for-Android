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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.constants

/** Thresholds and timing of the shake gesture. */
object ShakeDetectorConstants {
    /** Acceleration, in multiples of gravity, above which the device counts as shaking. */
    const val DEFAULT_THRESHOLD_G: Float = 2.5f

    /** Shakes a gesture needs: three back-and-forth movements. */
    const val DEFAULT_MINIMUM_SHAKES: Int = 6

    /** How long a gesture must last before it is reported. */
    const val DEFAULT_MINIMUM_DURATION_MILLIS: Long = 800L

    /** Quiet period after a reported shake, so one gesture reports once. */
    const val DEFAULT_COOLDOWN_MILLIS: Long = 1_500L

    /** How long shakes are gathered before a half-finished gesture is forgotten. */
    const val GESTURE_WINDOW_MILLIS: Long = 2_000L

    /** The reading of a device at rest: gravity alone. */
    const val REST_G: Float = 1f

    const val AXIS_COUNT: Int = 3

    const val NO_TIMESTAMP: Long = -1L
}
