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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse

import androidx.lifecycle.SavedStateHandle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.MorseConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.MorseStateConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.constants.MorseToolOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.contracts.MorseToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseInputError
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel

/**
 * The Morse & SOS tool: one message field that starts as SOS and flashes whatever it holds through the
 * shared Morse playback. Any spelling of SOS plays the SOS signal (see [MorseRepository.isSos]).
 *
 * The typed text survives process death, an emptied field included. Starting SOS counts as a use of
 * the SOS tool and starting any other message as a use of Morse, as when the two had separate modes; a
 * message that cannot be sent is not a use. Closing the sheet stops the playback.
 */
class MorseToolViewModel(
    private val repository: MorseRepository,
    telemetryRepository: TelemetryRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val reviewReadiness: ToolReviewReadiness = ToolReviewReadiness(),
) : LoggedScreenViewModel<MorseToolUiState, MorseToolEvent>(
    initialState = repository.stateFor(
        input = savedStateHandle[MorseStateConstants.INPUT_KEY] ?: MorseConstants.SOS_MESSAGE,
        playback = repository.state.value,
    ),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.QUICK_TOOLS.name,
    viewModelName = "MorseToolViewModel",
) {
    private val sosUsage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.SOS,
        reviewReadiness = reviewReadiness,
    )
    private val morseUsage = ToolUsageTracker(
        telemetryRepository = telemetryRepository,
        toolId = ToolkitTileIds.MORSE,
        reviewReadiness = reviewReadiness,
    )

    init {
        observePlayback()
    }

    override fun handleEvent(event: MorseToolEvent) {
        when (event) {
            is MorseToolEvent.InputChanged -> changeInput(event.input)
            MorseToolEvent.Toggle -> toggle()
            MorseToolEvent.Dismiss -> dismiss()
        }
    }

    /** The field is locked while a message flashes, so the preview always shows what is playing. */
    private fun changeInput(input: String) {
        if (currentState.playback.isActive) return
        val message: String = input.take(MorseConstants.MAXIMUM_MESSAGE_LENGTH)
        setState { repository.stateFor(input = message, playback = playback) }
        savedStateHandle[MorseStateConstants.INPUT_KEY] = message
    }

    private fun observePlayback() {
        repository.state.collectReport(action = MorseToolOperationNames.OBSERVE_PLAYBACK) { playback ->
            reviewReadiness.setOperationActive(toolId = ToolkitTileIds.MORSE, active = playback.isActive)
            setState { copy(playback = playback) }
        }
    }

    /** A message the torch could not send is not a use. */
    private fun toggle() {
        if (currentState.playback.isActive) {
            stopMessage()
            return
        }
        if (!currentState.canToggle) return

        val input: String = currentState.input
        val usage: ToolUsageTracker = if (currentState.isSos) sosUsage else morseUsage
        launchReport(action = MorseToolOperationNames.START_MESSAGE) {
            if (repository.start(input)) usage.markUsed()
        }
    }

    private fun dismiss() {
        stopMessage()
        sosUsage.endSession()
        morseUsage.endSession()
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.MORSE, active = false)
    }

    private fun stopMessage() {
        launchReport(action = MorseToolOperationNames.STOP_MESSAGE) {
            repository.stop()
        }
    }

    override fun onCleared() {
        reviewReadiness.setOperationActive(toolId = ToolkitTileIds.MORSE, active = false)
        super.onCleared()
    }
}

/**
 * The tool's state for [input]: whether it is SOS, why it cannot be sent, and the code it would
 * flash. Validation and the preview read the same normalized message that [MorseRepository.start]
 * plays.
 */
private fun MorseRepository.stateFor(input: String, playback: MorsePlaybackState): MorseToolUiState {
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
