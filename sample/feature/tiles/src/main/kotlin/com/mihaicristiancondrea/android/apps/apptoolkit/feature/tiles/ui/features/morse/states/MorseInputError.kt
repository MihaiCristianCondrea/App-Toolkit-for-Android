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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository

/** Why a typed message cannot be flashed. */
enum class MorseInputError {
    /** The message is empty or only whitespace. */
    Empty,

    /** The message is longer than [MorseRepository.MAXIMUM_MESSAGE_LENGTH]. */
    TooLong,

    /** The message has characters Morse code here cannot send: only letters, numbers and spaces can be. */
    UnsupportedCharacters,
}
