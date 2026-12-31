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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.DisposeTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.contracts.ProtractorToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.views.ProtractorTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ProtractorToolSheet(tile: ToolkitTile, onClose: () -> Unit, viewModel: ProtractorToolViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DisposeTool { viewModel.onEvent(ProtractorToolEvent.Dismiss) }
    ProtractorTool(tile = tile, state = state, onEvent = viewModel::onEvent, onClose = onClose)
}
