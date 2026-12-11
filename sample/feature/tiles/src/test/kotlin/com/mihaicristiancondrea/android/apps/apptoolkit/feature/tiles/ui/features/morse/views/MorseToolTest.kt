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

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseInputError
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseToolUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "en-rUS-w411dp-h891dp")
class MorseToolTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val ready = MorsePlaybackState(isAvailable = true)
    private val inputs = mutableListOf<String>()
    private var toggles = 0

    private fun show(state: MorseToolUiState) = compose.setContent {
        MaterialTheme {
            MorseTool(state = state, onInputChanged = { inputs += it }, onToggle = { toggles++ })
        }
    }

    @Test
    fun sosIsTitledSosAndStartsFlashing() {
        show(MorseToolUiState(input = "s.o.s.", isSos = true, previewCode = "... --- ...", playback = ready))

        compose.onNodeWithText("SOS").assertIsDisplayed()
        compose.onNodeWithText("s.o.s.").assertIsDisplayed()
        compose.onNodeWithText("Keep flashing light out of anyone's eyes.").assertIsDisplayed()
        compose.onNodeWithText("Start flashing").assertIsEnabled().performClick()

        assertEquals(1, toggles)
    }

    @Test
    fun anotherMessageIsTitledMorseMessage() {
        show(MorseToolUiState(input = "Send SOS", isSos = false, previewCode = "... . -. -.. / ... --- ...", playback = ready))

        compose.onNodeWithText("Morse message").assertIsDisplayed()
        compose.onNodeWithText("SOS").assertDoesNotExist()
    }

    @Test
    fun anEmptyMessageCannotStartAndOffersNoClearAction() {
        show(MorseToolUiState(input = "", isSos = false, inputError = MorseInputError.Empty, playback = ready))

        compose.onNodeWithText("Start flashing").assertIsNotEnabled()
        compose.onNodeWithText("Enter a message").assertIsDisplayed()
        compose.onNodeWithContentDescription("Clear message").assertDoesNotExist()
    }

    @Test
    fun anUnsupportedMessageCannotStartAndSaysWhy() {
        show(MorseToolUiState(input = "Hi!", isSos = false, inputError = MorseInputError.UnsupportedCharacters, playback = ready))

        compose.onNodeWithText("Start flashing").assertIsNotEnabled()
        compose.onNodeWithText("Use letters A–Z, numbers, and spaces only").assertIsDisplayed()
    }

    @Test
    fun theClearActionEmptiesTheField() {
        show(MorseToolUiState(input = "HELLO", isSos = false, previewCode = ".... . .-.. .-.. ---", playback = ready))

        compose.onNodeWithContentDescription("Clear message").performClick()

        assertEquals(listOf(""), inputs)
    }

    @Test
    fun whileFlashingTheFieldIsLockedAndTheButtonStops() {
        show(
            MorseToolUiState(
                input = "SOS",
                isSos = true,
                previewCode = "... --- ...",
                playback = ready.copy(isActive = true, message = "SOS", currentCharacter = 'O', currentCode = "---"),
            ),
        )

        compose.onNodeWithText("Stop").assertIsEnabled().performClick()
        compose.onNodeWithContentDescription("Clear message").assertDoesNotExist()
        compose.onNodeWithContentDescription("Flashing").assertIsDisplayed()

        assertEquals(1, toggles)
    }
}
