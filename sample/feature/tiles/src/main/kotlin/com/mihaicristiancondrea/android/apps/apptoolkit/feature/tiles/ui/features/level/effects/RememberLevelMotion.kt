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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.effects

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.LevelReading
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelMotion

/** Moves every part of the level to where [reading] has it, on the app's own springs. */
@Composable
internal fun rememberLevelMotion(reading: LevelReading): LevelMotion {
    val scheme = MaterialTheme.motionScheme
    val side = animateFloatAsState(reading.side, scheme.defaultSpatialSpec(), label = "level-side")
    val front = animateFloatAsState(reading.front, scheme.defaultSpatialSpec(), label = "level-front")
    val downX = animateFloatAsState(reading.downX, scheme.defaultSpatialSpec(), label = "level-down-x")
    val downY = animateFloatAsState(reading.downY, scheme.defaultSpatialSpec(), label = "level-down-y")
    val standing = animateSwitch(reading.standing, scheme.slowSpatialSpec(), label = "level-standing")
    val sideRound = animateSwitch(reading.sideLevel, scheme.defaultSpatialSpec(), label = "level-side-round")
    val frontRound = animateSwitch(reading.frontLevel, scheme.defaultSpatialSpec(), label = "level-front-round")
    val check = animateSwitch(reading.level, scheme.fastSpatialSpec(), label = "level-check")
    val sideLevel = animateSwitch(reading.sideLevel, scheme.defaultEffectsSpec(), label = "level-side-colors")
    val frontLevel = animateSwitch(reading.frontLevel, scheme.defaultEffectsSpec(), label = "level-front-colors")
    val level = animateSwitch(reading.level, scheme.defaultEffectsSpec(), label = "level-colors")
    return remember {
        LevelMotion(side, front, downX, downY, standing, sideRound, frontRound, check, sideLevel, frontLevel, level)
    }
}

@Composable
private fun animateSwitch(on: Boolean, spec: FiniteAnimationSpec<Float>, label: String): State<Float> =
    animateFloatAsState(targetValue = if (on) 1f else 0f, animationSpec = spec, label = label)
