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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.mappers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.MorseConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseInputError
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseToolUiState

/**
 * The tool's state for [input]: whether it is SOS, why it cannot be sent, and the code it would
 * flash. Validation and the preview read the same normalized message that [MorseRepository.start]
 * plays.
 */
internal fun MorseRepository.stateFor(input: String, playback: MorsePlaybackState): MorseToolUiState {
    val message: String = MorseRepository.normalize(input)
    val error: MorseInputError? = when {
        message.isEmpty() -> MorseInputError.Empty
        message.length > MorseConstants.MAXIMUM_MESSAGE_LENGTH -> MorseInputError.TooLong
        !MorseRepository.isSupportedMessage(message) -> MorseInputError.UnsupportedCharacters
        else -> null
    }
    return MorseToolUiState(
        input = input,
        isSos = MorseRepository.isSos(input),
        previewCode = if (error == null) previewCode(message) else "",
        inputError = error,
        playback = playback,
    )
}
