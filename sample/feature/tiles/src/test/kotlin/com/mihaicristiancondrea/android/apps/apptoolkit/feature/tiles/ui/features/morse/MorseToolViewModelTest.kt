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
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.MorseConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchCapabilities
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.DefaultMorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.FakeTorchRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.contracts.MorseToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.states.MorseInputError
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MorseToolViewModelTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()
    }

    private val torch = FakeTorchRepository()
    private val repository: MorseRepository = DefaultMorseRepository(
        torchRepository = torch,
        dispatchers = TestDispatchers(dispatcherExtension.testDispatcher),
    )

    private fun viewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        morse: MorseRepository = repository,
    ) = MorseToolViewModel(
        repository = morse,
        telemetryRepository = FakeTelemetryRepository(),
        savedStateHandle = savedStateHandle,
    )

    @Test
    fun `a first launch starts with SOS, ready to flash`() {
        val state = viewModel().state.value

        assertEquals("SOS", state.input)
        assertTrue(state.isSos)
        assertEquals("... --- ...", state.previewCode)
        assertNull(state.inputError)
        assertTrue(state.canToggle)
    }

    @Test
    fun `the typed message is saved and restored, an emptied field included`() {
        val handle = SavedStateHandle()
        viewModel(savedStateHandle = handle).onEvent(MorseToolEvent.InputChanged(input = "Hello there"))

        assertEquals("Hello there", viewModel(savedStateHandle = handle).state.value.input)

        viewModel(savedStateHandle = handle).onEvent(MorseToolEvent.InputChanged(input = ""))
        val restored = viewModel(savedStateHandle = handle).state.value

        assertEquals("", restored.input)
        assertFalse(restored.isSos)
        assertEquals(MorseInputError.Empty, restored.inputError)
        assertFalse(restored.canToggle)
    }

    @Test
    fun `every spelling of SOS is SOS, and the field keeps what was typed`() {
        val viewModel = viewModel()
        for (input in listOf("SOS", "sos", "S.O.S.", "s.o.s", "S O S", "  sOs  ", "S. O. S.", "S\nO\tS")) {
            viewModel.onEvent(MorseToolEvent.InputChanged(input = input))
            val state = viewModel.state.value

            assertEquals(input, state.input)
            assertTrue(state.isSos, input)
            assertEquals("... --- ...", state.previewCode, input)
            assertNull(state.inputError, input)
        }
    }

    @Test
    fun `a message that contains SOS is an ordinary Morse message`() {
        val viewModel = viewModel()
        for (input in listOf("Send SOS", "SOS now", "SOSO", "SO")) {
            viewModel.onEvent(MorseToolEvent.InputChanged(input = input))

            assertFalse(viewModel.state.value.isSos, input)
            assertNull(viewModel.state.value.inputError, input)
        }
        viewModel.onEvent(MorseToolEvent.InputChanged(input = "Send SOS"))
        assertEquals("... . -. -.. / ... --- ...", viewModel.state.value.previewCode)
    }

    @Test
    fun `an empty or unsupported message cannot start and shows no code`() {
        val viewModel = viewModel()
        for ((input, error) in listOf(
            "" to MorseInputError.Empty,
            "   " to MorseInputError.Empty,
            "Hi!" to MorseInputError.UnsupportedCharacters,
            "S.O.S. now" to MorseInputError.UnsupportedCharacters,
            "Ünïcode" to MorseInputError.UnsupportedCharacters,
        )) {
            viewModel.onEvent(MorseToolEvent.InputChanged(input = input))
            viewModel.onEvent(MorseToolEvent.Toggle)
            val state = viewModel.state.value

            assertEquals(error, state.inputError, input)
            assertEquals("", state.previewCode, input)
            assertFalse(state.canToggle, input)
            assertFalse(state.playback.isActive, input)
        }
    }

    @Test
    fun `a message longer than the limit is cut to it`() {
        val viewModel = viewModel()
        viewModel.onEvent(MorseToolEvent.InputChanged(input = "E".repeat(MorseConstants.MAXIMUM_MESSAGE_LENGTH + 5)))

        assertEquals(MorseConstants.MAXIMUM_MESSAGE_LENGTH, viewModel.state.value.input.length)
        assertNull(viewModel.state.value.inputError)
    }

    @Test
    fun `the torch flashes the message the preview shows`() {
        for (input in listOf("s.o.s.", "Send SOS", "  hello   world ", "SOS")) {
            val viewModel = viewModel()
            viewModel.onEvent(MorseToolEvent.InputChanged(input = input))
            val preview = viewModel.state.value.previewCode
            viewModel.onEvent(MorseToolEvent.Toggle)
            val playback = viewModel.state.value.playback

            assertTrue(playback.isActive, input)
            assertEquals(MorseRepository.normalize(input), playback.message, input)
            assertEquals(repository.previewCode(playback.message), preview, input)
            assertEquals(preview.substringBefore(' '), playback.currentCode, input)
            viewModel.onEvent(MorseToolEvent.Dismiss)
        }
    }

    @Test
    fun `start, stop and closing the sheet drive the shared playback`() {
        val viewModel = viewModel()

        viewModel.onEvent(MorseToolEvent.Toggle)
        assertTrue(viewModel.state.value.playback.isActive)
        assertEquals("SOS", repository.state.value.message)
        // The field is locked while a message flashes.
        viewModel.onEvent(MorseToolEvent.InputChanged(input = "HELLO"))
        assertEquals("SOS", viewModel.state.value.input)

        viewModel.onEvent(MorseToolEvent.Toggle)
        assertFalse(viewModel.state.value.playback.isActive)
        assertEquals(0, torch.state.value.currentLevel)

        viewModel.onEvent(MorseToolEvent.Toggle)
        viewModel.onEvent(MorseToolEvent.Dismiss)
        assertFalse(repository.state.value.isActive)
        assertEquals(0, torch.state.value.currentLevel)
    }

    @Test
    fun `nothing can start without a torch`() {
        val noTorch = DefaultMorseRepository(
            torchRepository = FakeTorchRepository(capabilities = TorchCapabilities(isAvailable = false, maximumLevel = 0)),
            dispatchers = TestDispatchers(dispatcherExtension.testDispatcher),
        )
        val viewModel = viewModel(morse = noTorch)

        assertFalse(viewModel.state.value.canToggle)
        viewModel.onEvent(MorseToolEvent.Toggle)
        assertFalse(viewModel.state.value.playback.isActive)
    }
}
