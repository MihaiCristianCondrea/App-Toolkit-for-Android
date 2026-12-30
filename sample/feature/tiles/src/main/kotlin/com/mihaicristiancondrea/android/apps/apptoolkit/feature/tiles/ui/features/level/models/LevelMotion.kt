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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models

import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue

/**
 * Everything that moves on the level. The drawing reads it while it runs, so a new reading moves the
 * bubbles without composing the tool again.
 *
 * @property standing How far the bubble is on its way to the liquid below a horizon, from 0 to 1.
 * @property sideRound How far the upper tube has lost its corners.
 * @property frontRound How far the side tube has lost its corners.
 * @property check How large the check is.
 * @property sideLevel How far the upper tube has the colours of a level side.
 * @property frontLevel How far the side tube has them.
 * @property level How far the vial has them.
 */
@Stable
internal class LevelMotion(
    side: State<Float>,
    front: State<Float>,
    downX: State<Float>,
    downY: State<Float>,
    standing: State<Float>,
    sideRound: State<Float>,
    frontRound: State<Float>,
    check: State<Float>,
    sideLevel: State<Float>,
    frontLevel: State<Float>,
    level: State<Float>,
) {
    val side: Float by side
    val front: Float by front
    val downX: Float by downX
    val downY: Float by downY
    val standing: Float by standing
    val sideRound: Float by sideRound
    val frontRound: Float by frontRound
    val check: Float by check
    val sideLevel: Float by sideLevel
    val frontLevel: Float by frontLevel
    val level: Float by level
}
