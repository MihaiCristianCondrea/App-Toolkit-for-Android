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
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.UpDirection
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
 * Which way is up for a phone turned as [rotationMatrix] says: the last row of the matrix, which
 * `SensorManager` fills with the world's upward direction as the phone sees it. Null when a part of it
 * is not a real number, so a level never draws a NaN tilt.
 */
internal fun upDirection(rotationMatrix: FloatArray): UpDirection? =
    UpDirection(x = rotationMatrix[6], y = rotationMatrix[7], z = rotationMatrix[8])
        .takeIf { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() }

/**
 * Writes the direction of an accelerometer reading to the last row of [rotationMatrix], for a phone whose
 * magnetometer is missing or has not answered yet. The rest of the matrix, which would say where north
 * is, stays empty. False while the phone falls or the sensor reports no pull.
 */
internal fun writeUpDirection(gravity: FloatArray, rotationMatrix: FloatArray): Boolean {
    val pull = gravity.fold(initial = 0f) { sum, part -> sum + part * part }
    if (pull <= SensorConstants.MINIMUM_SQUARED_GRAVITY) return false
    rotationMatrix.fill(element = 0f)
    gravity.forEachIndexed { axis, part -> rotationMatrix[6 + axis] = part / sqrt(pull) }
    return true
}
