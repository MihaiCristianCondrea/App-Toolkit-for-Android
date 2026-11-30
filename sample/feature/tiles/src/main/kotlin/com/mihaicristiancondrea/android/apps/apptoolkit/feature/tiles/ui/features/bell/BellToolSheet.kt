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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.contracts.BellToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.views.BellTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolSheetHeader
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.ui.effects.SuppressShakeToReport
import org.koin.compose.viewmodel.koinViewModel

/**
 * The Bell's sheet. It owns its header, because the header explains when the phone has no motion
 * sensor, and keeps shake-to-report off while the bell listens for shakes.
 */
@Composable
internal fun BellToolSheet(tile: ToolkitTile, onClose: () -> Unit, viewModel: BellToolViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SuppressShakeToReport()
    LifecycleResumeEffect(viewModel) {
        viewModel.onEvent(BellToolEvent.Open)
        onPauseOrDispose { viewModel.onEvent(BellToolEvent.Close) }
    }
    ToolSheetHeader(
        tile = if (state.motionAvailable) tile else tile.copy(summaryResId = R.string.bell_motion_unavailable),
        onClose = onClose,
    )
    BellTool(state = state, onRing = { viewModel.onEvent(BellToolEvent.Ring) })
}
