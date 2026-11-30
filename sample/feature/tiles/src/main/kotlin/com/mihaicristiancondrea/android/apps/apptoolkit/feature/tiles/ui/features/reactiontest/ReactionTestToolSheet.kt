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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.contracts.ReactionTestToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.views.ReactionTestTool
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ReactionTestToolSheet(autoStart: Boolean = false, viewModel: ReactionTestToolViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(autoStart) { if (autoStart) viewModel.onEvent(ReactionTestToolEvent.Start) }
    LifecycleStartEffect(viewModel) {
        onStopOrDispose { viewModel.onEvent(ReactionTestToolEvent.Dismiss) }
    }
    ReactionTestTool(
        state = state,
        onStart = { viewModel.onEvent(ReactionTestToolEvent.Start) },
        onTap = { viewModel.onEvent(ReactionTestToolEvent.Tap) },
        onReset = { viewModel.onEvent(ReactionTestToolEvent.Reset) },
    )
}
