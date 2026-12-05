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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.sos

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.MorseToolViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.contracts.MorseToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.sos.contracts.SosToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.views.MorseTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.sos.views.SosTool
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun SosToolSheet(viewModel: SosToolViewModel = koinViewModel(), morse: MorseToolViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by morse.state.collectAsStateWithLifecycle()
    var messageMode by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    LifecycleStartEffect(viewModel, morse) {
        onStopOrDispose {
            viewModel.onEvent(SosToolEvent.Dismiss)
            morse.onEvent(MorseToolEvent.Dismiss)
        }
    }
    androidx.compose.foundation.layout.Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        androidx.compose.material3.SingleChoiceSegmentedButtonRow(androidx.compose.ui.Modifier.fillMaxWidth()) {
            listOf(false,true).forEachIndexed { index, selected ->
                SegmentedButton(selected = messageMode == selected, enabled = !state.isActive && !message.playback.isActive,
                    onClick = { messageMode = selected }, shape = androidx.compose.material3.SegmentedButtonDefaults.itemShape(index,2)) {
                    androidx.compose.material3.Text(if (selected) androidx.compose.ui.res.stringResource(com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R.string.morse_mode) else "SOS")
                }
            }
        }
        if (messageMode) MorseTool(message, { morse.onEvent(MorseToolEvent.InputChanged(it)) }, { morse.onEvent(MorseToolEvent.Toggle) })
        else SosTool(state.isActive) { viewModel.onEvent(SosToolEvent.Toggle) }
    }
}
