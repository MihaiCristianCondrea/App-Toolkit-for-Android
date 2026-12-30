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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.StartStopTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.contracts.LevelToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.views.LevelTool
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun LevelToolSheet(viewModel: LevelToolViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StartStopTool(
        start = { viewModel.onEvent(LevelToolEvent.Open) },
        stop = { viewModel.onEvent(LevelToolEvent.Dismiss) },
    )
    StartStopTool(
        start = { viewModel.onEvent(LevelToolEvent.StartSensor) },
        stop = { viewModel.onEvent(LevelToolEvent.StopSensor) },
    )
    LevelTool(state = state, onEvent = viewModel::onEvent)
}
