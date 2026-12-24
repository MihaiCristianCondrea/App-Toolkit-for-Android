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

/** Proportions of a drawn snow crystal. */
internal object SnowCrystalConstants {
    const val TWO_PI: Float = (2 * PI).toFloat()
    const val CRYSTAL_STROKE: Float = 0.2f
    const val ARMS: Int = 6
    const val BRANCH_POSITION: Float = 0.55f
    const val BRANCH_LENGTH: Float = 0.35f
    const val BRANCH_ANGLE: Float = (PI / 4).toFloat()
    val SIDES: FloatArray = floatArrayOf(-1f, 1f)
}
