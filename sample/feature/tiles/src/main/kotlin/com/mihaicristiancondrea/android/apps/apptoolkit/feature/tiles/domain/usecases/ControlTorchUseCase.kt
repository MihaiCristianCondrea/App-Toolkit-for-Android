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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TorchPreset
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.TorchRepository

/**
 * Changes the torch by hand. Morse and SOS playback own the torch while they run, so each change
 * stops that playback first and waits for its final torch-off command. Morse depends on the torch
 * repository, so the torch repository cannot own this rule.
 */
class ControlTorchUseCase(
    private val torch: TorchRepository,
    private val morse: MorseRepository,
) {
    suspend fun setLevel(level: Int) {
        morse.stop()
        torch.setLevel(level)
    }

    suspend fun applyPreset(preset: TorchPreset) {
        morse.stop()
        torch.applyPreset(preset)
    }

    suspend fun cyclePreset() {
        morse.stop()
        torch.cyclePreset()
    }

    suspend fun turnOff() {
        morse.stop()
        torch.turnOff()
    }
}
