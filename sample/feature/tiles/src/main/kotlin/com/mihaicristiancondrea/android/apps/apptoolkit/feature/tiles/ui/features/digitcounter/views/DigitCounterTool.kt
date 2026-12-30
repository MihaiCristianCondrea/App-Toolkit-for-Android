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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.contracts.DigitCounterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.states.DigitCounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/** A field for any text, and under it how many digits the text has. */
@Composable
internal fun DigitCounterTool(
    state: DigitCounterToolUiState,
    onEvent: (DigitCounterToolEvent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.large)) {
        OutlinedTextField(
            value = state.text,
            onValueChange = { text -> onEvent(DigitCounterToolEvent.TextChanged(text = text)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(id = R.string.tool_digit_counter_input)) },
            trailingIcon = if (state.text.isEmpty()) null else {
                {
                    IconButton(onClick = { onEvent(DigitCounterToolEvent.TextChanged(text = "")) }) {
                        Icon(
                            imageVector = ToolSymbols.Close,
                            contentDescription = stringResource(id = R.string.tool_digit_counter_clear),
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
            minLines = 3,
            maxLines = 6,
        )
        DigitCountCard(digits = state.digits)
    }
}
