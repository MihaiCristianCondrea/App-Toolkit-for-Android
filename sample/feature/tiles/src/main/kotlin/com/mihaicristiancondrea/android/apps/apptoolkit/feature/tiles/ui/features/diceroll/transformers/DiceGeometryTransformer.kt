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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.transformers

import androidx.compose.ui.geometry.Offset
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.CAMERA_DISTANCE
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceRollToolConstants.FULL_ROTATION_DEGREES
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun Vec3.rotate(
    rotationX: Double,
    rotationY: Double,
    rotationZ: Double,
): Vec3 {
    val cosX = cos(rotationX).toFloat()
    val sinX = sin(rotationX).toFloat()
    val cosY = cos(rotationY).toFloat()
    val sinY = sin(rotationY).toFloat()
    val cosZ = cos(rotationZ).toFloat()
    val sinZ = sin(rotationZ).toFloat()

    var rotatedX = x
    var rotatedY = y * cosX - z * sinX
    var rotatedZ = y * sinX + z * cosX

    val afterYRotationX = rotatedX * cosY + rotatedZ * sinY
    val afterYRotationZ = -rotatedX * sinY + rotatedZ * cosY

    rotatedX = afterYRotationX
    rotatedZ = afterYRotationZ

    val afterZRotationX = rotatedX * cosZ - rotatedY * sinZ
    val afterZRotationY = rotatedX * sinZ + rotatedY * cosZ

    rotatedX = afterZRotationX
    rotatedY = afterZRotationY

    return Vec3(
        x = rotatedX,
        y = rotatedY,
        z = rotatedZ,
    )
}

internal fun Vec3.project(
    center: Offset,
    cubeHalfSize: Float,
): Offset {
    val perspective: Float = CAMERA_DISTANCE / (CAMERA_DISTANCE - z)

    return Offset(
        x = center.x + x * cubeHalfSize * perspective,
        y = center.y + y * cubeHalfSize * perspective,
    )
}

internal fun bilinear(
    corners: List<Offset>,
    u: Float,
    v: Float,
): Offset {
    val top = lerp(
        start = corners[0],
        end = corners[1],
        fraction = u,
    )

    val bottom = lerp(
        start = corners[3],
        end = corners[2],
        fraction = u,
    )

    return lerp(
        start = top,
        end = bottom,
        fraction = v,
    )
}

internal fun lerp(
    start: Offset,
    end: Offset,
    fraction: Float,
): Offset {
    return Offset(
        x = start.x + (end.x - start.x) * fraction,
        y = start.y + (end.y - start.y) * fraction,
    )
}

internal fun nextSettledAngle(
    currentValue: Float,
    extraTurns: Int,
    settledDegrees: Float,
): Float {
    val normalizedCurrent: Float = normalizedDegrees(currentValue)
    val deltaToSettled: Float = normalizedDegrees(settledDegrees - normalizedCurrent)

    return currentValue + extraTurns * FULL_ROTATION_DEGREES + deltaToSettled
}

internal fun normalizedDegrees(value: Float): Float {
    return ((value % FULL_ROTATION_DEGREES) + FULL_ROTATION_DEGREES) % FULL_ROTATION_DEGREES
}

internal fun Float.toRadians(): Double {
    return this.toDouble() * PI / 180.0
}
