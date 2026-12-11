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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.styles

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionTestPhase

/** The fixed green the tap target turns when it is time to tap, in every theme and tool accent. */
internal val ReactionSignalColor: Color = Color(0xFF2E7D32)

/**
 * The tap target's colour in each [phase]. These are feedback colours, not the tool's card colours:
 * waiting and a false start use the [scheme]'s error roles and the signal is [ReactionSignalColor], so
 * the gold Measure card never changes what green and red mean.
 */
internal fun reactionContainerColor(phase: ReactionTestPhase, scheme: ColorScheme): Color = when (phase) {
    ReactionTestPhase.Idle -> scheme.surfaceContainerHigh
    ReactionTestPhase.Waiting -> scheme.errorContainer.copy(alpha = 0.3f)
    ReactionTestPhase.Signal -> ReactionSignalColor
    ReactionTestPhase.Result -> scheme.primaryContainer
    ReactionTestPhase.FalseStart -> scheme.errorContainer
}

/** The text and icon colour on [reactionContainerColor] for the same [phase]. */
internal fun reactionContentColor(phase: ReactionTestPhase, scheme: ColorScheme): Color = when (phase) {
    ReactionTestPhase.Signal -> Color.White
    ReactionTestPhase.FalseStart -> scheme.onErrorContainer
    ReactionTestPhase.Result -> scheme.onPrimaryContainer
    else -> scheme.onSurface
}
