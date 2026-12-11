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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.morse.contracts

/** What the Morse & SOS tool asks its ViewModel to do. */
sealed interface MorseToolEvent {
    /** The user typed in, or cleared, the message field. */
    data class InputChanged(val input: String) : MorseToolEvent

    /** Flashes the typed message, or stops the playback when a message is flashing. */
    data object Toggle : MorseToolEvent

    /** The tool's sheet closed, which stops the playback. */
    data object Dismiss : MorseToolEvent
}
