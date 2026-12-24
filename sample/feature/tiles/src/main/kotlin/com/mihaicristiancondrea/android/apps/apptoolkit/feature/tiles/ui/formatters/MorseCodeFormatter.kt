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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.MorseRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.MorseSymbolConstants

/**
 * Formats [code], as [MorseRepository.previewCode] spells it, for display. Dots become middle dots
 * (`·`) and dashes minus signs (`−`), which sit on the same line, where `.` and `-` do not. The
 * symbols of one character are held together by a word joiner, so a long message wraps only between
 * characters and never splits one character's code across two lines.
 */
internal fun formatMorseCode(code: String): String =
    code.split(' ').joinToString(separator = " ") { group ->
        group.map { symbol ->
            when (symbol) {
                '.' -> MorseSymbolConstants.MORSE_DOT
                '-' -> MorseSymbolConstants.MORSE_DASH
                else -> symbol
            }
        }.joinToString(separator = MorseSymbolConstants.WORD_JOINER)
    }
