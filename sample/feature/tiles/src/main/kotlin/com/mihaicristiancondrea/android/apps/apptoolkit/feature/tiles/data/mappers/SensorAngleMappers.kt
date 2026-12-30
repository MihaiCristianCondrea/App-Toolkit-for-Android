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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.mappers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.SensorConstants
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * The compass heading for an azimuth of [radians], as `SensorManager.getOrientation` gives it, in
 * degrees from 0 to 360. Null when the azimuth is not a real number.
 */
internal fun azimuthDegrees(radians: Float): Float? {
    if (!radians.isFinite()) return null
    val degrees = Math.toDegrees(radians.toDouble()).toFloat()
    return degrees.mod(SensorConstants.FULL_TURN).let { if (it == 0f) 0f else it }
}

/**
 * Pitch and roll in degrees for angles in radians, as `SensorManager.getOrientation` gives them.
 * Null when either is not a real number, so a level never draws a NaN tilt.
 */
internal fun tiltDegrees(pitchRadians: Float, rollRadians: Float): Pair<Float, Float>? {
    if (!pitchRadians.isFinite() || !rollRadians.isFinite()) return null
    return Math.toDegrees(pitchRadians.toDouble()).toFloat() to Math.toDegrees(rollRadians.toDouble()).toFloat()
}

/**
 * Pitch and roll in degrees from an accelerometer reading alone, for a phone whose magnetometer is
 * missing or has not answered yet. Null while the phone falls or the sensor reports no pull.
 */
internal fun gravityTiltDegrees(gravity: FloatArray): Pair<Float, Float>? {
    val (x, y, z) = gravity
    if (x * x + y * y + z * z <= SensorConstants.MINIMUM_SQUARED_GRAVITY) return null
    val pitch = Math.toDegrees(atan2(y.toDouble(), z.toDouble())).toFloat()
    val roll = Math.toDegrees(atan2(-x.toDouble(), sqrt((y * y + z * z).toDouble()))).toFloat()
    return pitch to roll
}
