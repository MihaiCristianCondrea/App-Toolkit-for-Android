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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.MorseConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository

/**
 * State rendered by the Morse & SOS tool.
 *
 * @property input The message as the user typed it, shown unchanged. A first launch starts with SOS.
 * @property isSos Whether [input] spells SOS, so the signal card is titled SOS and the torch plays the
 * SOS signal. See [MorseRepository.isSos].
 * @property previewCode The code the torch would flash for [input], as [MorseRepository.previewCode]
 * spells it. Empty while [inputError] is set, since nothing would flash.
 * @property inputError Why [input] cannot be sent, or null when it can.
 * @property playback The shared Morse playback.
 */
@Immutable
data class MorseToolUiState(
    val input: String = MorseConstants.SOS_MESSAGE,
    val isSos: Boolean = true,
    val previewCode: String = "",
    val inputError: MorseInputError? = null,
    val playback: MorsePlaybackState = MorsePlaybackState(),
) {
    /** Whether the primary action is enabled: it stops a running message, or starts a valid one. */
    val canToggle: Boolean
        get() = playback.isActive || (playback.isAvailable && inputError == null)
}
