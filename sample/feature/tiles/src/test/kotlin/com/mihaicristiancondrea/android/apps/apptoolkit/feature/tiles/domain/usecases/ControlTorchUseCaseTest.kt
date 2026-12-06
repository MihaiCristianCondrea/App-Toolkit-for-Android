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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchPreset
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.FakeTorchRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.TorchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class ControlTorchUseCaseTest {
    private val calls = mutableListOf<String>()
    private val torch = RecordingTorchRepository(FakeTorchRepository(), calls)
    private val morse = RecordingMorseRepository(calls)
    private val controlTorch = ControlTorchUseCase(torch = torch, morse = morse)

    @Test
    fun `a level change stops Morse before the torch moves`() = runTest {
        controlTorch.setLevel(3)

        assertEquals(listOf("morse.stop", "torch.setLevel(3)"), calls)
        assertEquals(3, torch.state.value.currentLevel)
    }

    @Test
    fun `a preset stops Morse before the torch moves`() = runTest {
        controlTorch.applyPreset(TorchPreset.Maximum)

        assertEquals(listOf("morse.stop", "torch.applyPreset(Maximum)"), calls)
        assertEquals(4, torch.state.value.currentLevel)
    }

    @Test
    fun `cycling the preset stops Morse first`() = runTest {
        controlTorch.cyclePreset()

        assertEquals(listOf("morse.stop", "torch.cyclePreset"), calls)
    }

    @Test
    fun `turning off stops Morse first`() = runTest {
        controlTorch.turnOff()

        assertEquals(listOf("morse.stop", "torch.turnOff"), calls)
    }
}

private class RecordingTorchRepository(
    private val delegate: TorchRepository,
    private val calls: MutableList<String>,
) : TorchRepository by delegate {
    override fun setLevel(level: Int) {
        calls += "torch.setLevel($level)"
        delegate.setLevel(level)
    }

    override fun applyPreset(preset: TorchPreset) {
        calls += "torch.applyPreset($preset)"
        delegate.applyPreset(preset)
    }

    override fun cyclePreset() {
        calls += "torch.cyclePreset"
        delegate.cyclePreset()
    }

    override fun turnOff() {
        calls += "torch.turnOff"
        delegate.turnOff()
    }
}

private class RecordingMorseRepository(private val calls: MutableList<String>) : MorseRepository {
    override val state: StateFlow<MorsePlaybackState> = MutableStateFlow(MorsePlaybackState())

    override suspend fun start(message: String): Boolean = true

    override fun previewCode(message: String): String = message

    override suspend fun stop() {
        calls += "morse.stop"
    }
}
