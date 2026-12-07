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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseInputError
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.formatMorseCode
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.SignalPanel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.ButtonMeasurements
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton

/**
 * The Morse & SOS tool: the signal card, one message field and one Start flashing / Stop button.
 *
 * The card is titled SOS when the message spells SOS and Morse message otherwise, and shows the code
 * the torch will flash. While a message flashes, the field is locked and the card's status shows the
 * character flashing now. The field's supporting line holds the safety guidance, or why the message
 * cannot be sent, so the button below it never moves.
 */
@Composable
fun MorseTool(
    state: MorseToolUiState,
    onInputChanged: (String) -> Unit,
    onToggle: () -> Unit,
) {
    val playback = state.playback
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val flashing = stringResource(id = R.string.morse_active)
    val status: String = when {
        playback.isActive && playback.currentCharacter != null -> stringResource(
            id = R.string.morse_current_character,
            playback.currentCharacter.toString(),
            formatMorseCode(code = playback.currentCode),
        )
        playback.isActive -> flashing
        else -> stringResource(id = R.string.morse_ready)
    }
    // An empty message is not an error the user made, so it reads as a hint rather than in red.
    val supportingText: String = when (state.inputError) {
        null -> stringResource(id = R.string.signal_guidance)
        MorseInputError.Empty -> stringResource(id = R.string.morse_error_empty)
        MorseInputError.TooLong -> stringResource(id = R.string.morse_error_length)
        MorseInputError.UnsupportedCharacters -> stringResource(id = R.string.morse_error_characters)
    }
    val isError: Boolean = state.inputError != null && state.inputError != MorseInputError.Empty

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.medium),
    ) {
        SignalPanel(
            title = if (state.isSos) stringResource(id = R.string.tile_sos_title) else stringResource(id = R.string.morse_mode),
            status = status,
            statusDescription = if (playback.isActive) flashing else status,
            code = formatMorseCode(code = state.previewCode),
        )

        OutlinedTextField(
            value = state.input,
            onValueChange = onInputChanged,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester = focusRequester),
            enabled = !playback.isActive,
            label = { Text(text = stringResource(id = R.string.morse_message_label)) },
            trailingIcon = if (state.input.isNotEmpty() && !playback.isActive) {
                {
                    IconButton(
                        onClick = {
                            onInputChanged("")
                            // Clearing is a step towards typing a new message, so the field keeps focus.
                            focusRequester.requestFocus()
                        },
                    ) {
                        Icon(
                            imageVector = ToolSymbols.Close,
                            contentDescription = stringResource(id = R.string.morse_clear_message),
                        )
                    }
                }
            } else {
                null
            },
            supportingText = { Text(text = supportingText) },
            isError = isError,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            shape = RoundedCornerShape(size = 24.dp),
            maxLines = 3,
        )

        GeneralButton(
            onClick = {
                // The keyboard would cover the card that shows what is flashing.
                focusManager.clearFocus()
                onToggle()
            },
            modifier = Modifier.fillMaxWidth(),
            measurements = ButtonMeasurements.Medium,
            enabled = state.canToggle,
            label = stringResource(id = if (playback.isActive) R.string.morse_stop else R.string.morse_start),
        )
    }
}
