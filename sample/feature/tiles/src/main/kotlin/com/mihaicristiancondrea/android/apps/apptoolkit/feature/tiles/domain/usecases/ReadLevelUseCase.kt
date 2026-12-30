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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.UpDirection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.constants.LevelConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.LevelReading
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.round

/**
 * Reads the level from the way up points.
 *
 * A phone that lies on its back is measured along its width and its height. One that stands is measured
 * from the edge it stands on, and by how far it leans back.
 */
class ReadLevelUseCase {

    /** The reading for [up]. The [last] one decides at a limit, so nothing switches back and forth there. */
    operator fun invoke(up: UpDirection, last: LevelReading): LevelReading {
        val lean = degrees(sine = up.z)
        val standing = abs(lean) < if (last.standing) LevelConstants.STAY_STANDING_DEGREES else LevelConstants.STAND_DEGREES
        val turn = Math.toDegrees(atan2(y = -up.x, x = up.y).toDouble()).toFloat()
        val side = if (standing) {
            turn - round(turn / LevelConstants.QUARTER_TURN) * LevelConstants.QUARTER_TURN
        } else {
            degrees(sine = -up.x)
        }
        val front = if (standing) lean else degrees(sine = up.y)
        val pull = hypot(up.x, up.y)
        val clear = pull >= LevelConstants.MINIMUM_PULL
        return LevelReading(
            side = side,
            front = front,
            downX = if (clear) -up.x / pull else last.downX,
            downY = if (clear) up.y / pull else last.downY,
            standing = standing,
            sideLevel = isLevel(tilt = side, wasLevel = last.sideLevel),
            frontLevel = isLevel(tilt = front, wasLevel = last.frontLevel),
        )
    }

    private fun degrees(sine: Float): Float =
        Math.toDegrees(asin(sine.coerceIn(minimumValue = -1f, maximumValue = 1f)).toDouble()).toFloat()

    private fun isLevel(tilt: Float, wasLevel: Boolean): Boolean =
        abs(tilt) <= if (wasLevel) LevelConstants.STAY_LEVEL_DEGREES else LevelConstants.LEVEL_DEGREES
}
