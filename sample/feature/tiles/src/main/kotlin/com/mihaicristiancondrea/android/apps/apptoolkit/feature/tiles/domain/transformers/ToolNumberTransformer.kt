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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.transformers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.constants.ToolNumberPatternConstants
import java.math.BigDecimal
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.constants.ToolNumberConstants

/**
 * Reads localized decimal tool input as a [BigDecimal].
 *
 * Grouping separators are not supported. Dot, comma and the Arabic decimal mark separate the
 * fraction, Unicode digits and the Unicode minus sign are accepted, and input longer than
 * [ToolNumberConstants.MAX_INPUT_LENGTH] trimmed characters returns null.
 */
internal fun toToolDecimalOrNull(input: String): BigDecimal? {
    val number = normalizeToolNumber(input = input) ?: return null
    if (!ToolNumberPatternConstants.DECIMAL_NUMBER.matches(number)) return null
    return number.toBigDecimalOrNull()
}

/**
 * Reads localized integer tool input as a [Long], returning null when it is not an integer, does
 * not fit a [Long] or is longer than [ToolNumberConstants.MAX_INPUT_LENGTH] trimmed characters.
 */
internal fun toToolLongOrNull(input: String): Long? =
    normalizeToolNumber(input = input)?.toLongOrNull()

/**
 * Rewrites trimmed input in ASCII digits, `.` as the decimal mark and `-` as the minus sign, or
 * returns null when it is too long.
 */
private fun normalizeToolNumber(input: String): String? {
    val trimmed = input.trim()
    if (trimmed.length > ToolNumberConstants.MAX_INPUT_LENGTH) return null
    return buildString {
        for (character in trimmed) {
            when {
                character == ',' || character == '\u066b' -> append('.')
                character == '\u2212' -> append('-')
                Character.isDigit(character) -> append(Character.digit(character, 10))
                else -> append(character)
            }
        }
    }
}
