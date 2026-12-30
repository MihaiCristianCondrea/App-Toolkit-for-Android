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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models

/**
 * How the phone lies or stands.
 *
 * @property side The tilt from side to side in degrees. Above zero, the left side is the higher one.
 * @property front The tilt from front to back in degrees. Above zero, the top is the higher end.
 * @property downX How far down points to the screen's right side.
 * @property downY How far down points to the screen's bottom.
 * @property standing Whether the phone stands on an edge instead of lying on its back.
 */
data class LevelReading(
    val side: Float = 0f,
    val front: Float = 0f,
    val downX: Float = 0f,
    val downY: Float = 1f,
    val standing: Boolean = false,
    val sideLevel: Boolean = false,
    val frontLevel: Boolean = false,
) {
    /** Whether both directions are level. */
    val level: Boolean = sideLevel && frontLevel
}
