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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.effects

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.animateOrFollow
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.mappers.unitsOn
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerLinesMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerStripMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import kotlinx.coroutines.launch

/** Moves every part of the ruler to where [state] has it, on the app's own springs. */
@Composable
internal fun rememberRulerMotion(state: RulerToolUiState): RulerMotion {
    val shown = state.shown
    val scheme = MaterialTheme.motionScheme
    val start = rememberStripMotion(shown.unitsOn(RulerEdge.Start))
    val end = rememberStripMotion(shown.unitsOn(RulerEdge.End))
    val metric = rememberLinesMotion(state, RulerUnits.Metric)
    val imperial = rememberLinesMotion(state, RulerUnits.Imperial)
    val back = animateFloatAsState(if (shown.countFromEnd) 1f else 0f, scheme.defaultSpatialSpec(), label = "rulerZero")
    val scale = animateOrFollow(state.shownScale, remember(scheme) { scheme.defaultSpatialSpec() }, state.settings)
    val advanced = animateFloatAsState(if (state.settings.advanced) 1f else 0f, scheme.defaultSpatialSpec(), label = "rulerAdvanced")
    val range = animateFloatAsState(if (state.settings.advanced) 1f else 0f, scheme.defaultEffectsSpec(), label = "rulerRange")
    val sixteenths = animateFloatAsState(if (shown.inchDivisions >= 16) 1f else 0f, scheme.defaultSpatialSpec(), label = "rulerSixteenths")
    val thirtySeconds = animateFloatAsState(if (shown.inchDivisions >= 32) 1f else 0f, scheme.defaultSpatialSpec(), label = "rulerThirtySeconds")
    val readingInches = animateFloatAsState(if (shown.units == RulerUnits.Imperial) 1f else 0f, scheme.slowEffectsSpec(), label = "rulerReading")
    return remember {
        RulerMotion(start, end, metric, imperial, back, scale, advanced, range, sixteenths, thirtySeconds, readingInches)
    }
}

@Composable
private fun rememberLinesMotion(state: RulerToolUiState, units: RulerUnits): RulerLinesMotion {
    val scheme = MaterialTheme.motionScheme
    val glide = remember(scheme) { scheme.slowEffectsSpec<Float>() }
    val from = animateOrFollow(state.from(units), glide, state.settings)
    val to = animateOrFollow(state.to(units), glide, state.settings)
    return remember { RulerLinesMotion(from, to) }
}

/**
 * Folds the scale into its edge when its side is left empty, and unfolds it when it comes back or the
 * ruler opens. A scale that stays on its side stays open and only changes to [units]; one that is
 * folded away takes them at once.
 */
@Composable
private fun rememberStripMotion(units: RulerUnits?): RulerStripMotion {
    val scheme = MaterialTheme.motionScheme
    val open = remember { Animatable(0f) }
    val inches = remember { Animatable(if (units == RulerUnits.Imperial) 1f else 0f) }
    val latestUnits by rememberUpdatedState(units)
    LaunchedEffect(scheme) {
        snapshotFlow { latestUnits }.collect { next ->
            if (next == null) {
                launch { open.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                return@collect
            }
            val folded = open.value < 0.01f
            val target = if (next == RulerUnits.Imperial) 1f else 0f
            launch { if (folded) inches.snapTo(target) else inches.animateTo(target, scheme.defaultSpatialSpec()) }
            launch { open.animateTo(1f, scheme.defaultSpatialSpec()) }
        }
    }
    return remember { RulerStripMotion(open.asState(), inches.asState()) }
}
