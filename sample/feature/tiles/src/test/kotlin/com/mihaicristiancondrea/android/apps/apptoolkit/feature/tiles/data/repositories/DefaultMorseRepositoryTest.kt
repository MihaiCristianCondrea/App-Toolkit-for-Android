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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchCapabilities
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchPreset
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultMorseRepositoryTest {

    @Test
    fun `encoder supports the reference alphabet`() {
        assertEquals("...", MorseRepository.MORSE_ALPHABET.getValue('S'))
        assertEquals("---", MorseRepository.MORSE_ALPHABET.getValue('O'))
        assertEquals("-----", MorseRepository.MORSE_ALPHABET.getValue('0'))
        assertTrue(MorseRepository.isSupportedMessage("SOS 123"))
        assertFalse(MorseRepository.isSupportedMessage("SOS!"))
    }

    @Test
    fun `playback publishes current character and flashes maximum strength`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val torch = MorseRecordingTorchRepository()
        val repository = DefaultMorseRepository(torch, TestDispatchers(dispatcher))

        assertTrue(repository.start("e"))
        runCurrent()

        assertEquals('E', repository.state.value.currentCharacter)
        assertEquals(".", repository.state.value.currentCode)
        assertEquals("Maximum", torch.commands.last())

        advanceTimeBy(200.milliseconds)
        runCurrent()

        assertEquals("Off", torch.commands.last())
        repository.stop()
    }

    @Test
    fun `replacing playback prevents cancelled job from turning off new message`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val torch = MorseRecordingTorchRepository()
        val repository = DefaultMorseRepository(torch, TestDispatchers(dispatcher))

        repository.start("E")
        runCurrent()
        repository.start("T")
        runCurrent()

        assertTrue(repository.state.value.isActive)
        assertEquals("T", repository.state.value.message)
        assertEquals("Maximum", torch.commands.last())
        repository.stop()
    }

    @Test
    fun `stopping with nothing playing leaves the torch alone`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val torch = MorseRecordingTorchRepository()
        val repository = DefaultMorseRepository(torch, TestDispatchers(dispatcher))

        // The Flash Dimmer and its tile stop Morse before every level change; that must not switch the torch off.
        repository.stop()
        runCurrent()

        assertEquals(emptyList<String>(), torch.commands)
    }
}

private class MorseRecordingTorchRepository : TorchRepository {
    private val mutableState = MutableStateFlow(
        TorchState(capabilities = TorchCapabilities(isAvailable = true, maximumLevel = 4))
    )
    override val state: StateFlow<TorchState> = mutableState
    val commands = mutableListOf<String>()

    override fun setLevel(level: Int) = Unit

    override fun applyPreset(preset: TorchPreset) {
        commands += preset.name
    }

    override fun cyclePreset() = Unit

    override fun turnOff() {
        commands += "Off"
    }

    override fun clearError() = Unit
}
