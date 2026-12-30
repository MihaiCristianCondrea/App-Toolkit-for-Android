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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.contracts.WheelToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.states.WheelToolUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

@Composable
internal fun WheelTool(state: WheelToolUiState, onEvent: (WheelToolEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        OutlinedTextField(value = state.text, onValueChange = { onEvent(WheelToolEvent.ChoicesChanged(it)) },
            label = { Text(stringResource(R.string.wheel_choices)) }, supportingText = { Text(stringResource(R.string.wheel_hint)) },
            enabled = !state.spinning, minLines = 3, maxLines = 5, isError = !state.valid && state.text.isNotBlank(), modifier = Modifier.fillMaxWidth())
        val outer = MaterialTheme.shapes.extraLarge
        val inner = MaterialTheme.shapes.small
        Surface(shape = outer.copy(bottomStart = inner.bottomStart, bottomEnd = inner.bottomEnd), color = MaterialTheme.colorScheme.secondaryContainer) {
            Box(Modifier.fillMaxWidth().padding(MaterialTheme.spacing.large), contentAlignment = Alignment.Center) {
                DecisionWheelVisual(state, onSettled = { onEvent(WheelToolEvent.Settled) })
            }
        }
        Surface(shape = outer.copy(topStart = inner.topStart, topEnd = inner.topEnd), color = MaterialTheme.colorScheme.secondaryContainer) {
            Column(Modifier.fillMaxWidth().padding(MaterialTheme.spacing.medium).semantics { liveRegion = LiveRegionMode.Polite }, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(if (state.spinning) R.string.wheel_spinning else R.string.wheel_result), style = MaterialTheme.typography.labelSmall)
                Text(if (state.spinning) stringResource(R.string.wheel_spinning) else state.winner ?: stringResource(R.string.wheel_ready), style = MaterialTheme.typography.headlineSmall)
            }
        }
        Button(onClick = { onEvent(WheelToolEvent.Spin) }, enabled = state.valid && !state.spinning, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text(stringResource(R.string.wheel_spin)) }
        if (!state.valid && state.text.isNotBlank()) Text(stringResource(R.string.wheel_invalid), color = MaterialTheme.colorScheme.error)
    }
}
