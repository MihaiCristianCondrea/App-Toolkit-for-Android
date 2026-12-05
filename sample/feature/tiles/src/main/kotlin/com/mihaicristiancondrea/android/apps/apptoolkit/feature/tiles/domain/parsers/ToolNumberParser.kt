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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.parsers

import java.math.BigDecimal

/**
 * Parses localized numeric tool input into a [BigDecimal].
 *
 * Grouping separators are unsupported; dot, comma and Arabic decimal marks represent a fraction,
 * Unicode digits are normalized to ASCII, and inputs longer than 64 trimmed characters return null.
 */
internal fun parseToolDecimalOrNull(input: String): BigDecimal? {
    val number = normalizeToolNumber(input = input) ?: return null
    if (!DECIMAL.matches(number)) return null
    return number.toBigDecimalOrNull()
}

/**
 * Parses localized integer tool input into a [Long], returning null when invalid or longer than
 * 64 trimmed characters.
 */
internal fun parseToolLongOrNull(input: String): Long? =
    normalizeToolNumber(input = input)?.toLongOrNull()

private fun normalizeToolNumber(input: String): String? {
    val trimmed = input.trim()
    if (trimmed.length > 64) return null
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

private val DECIMAL = Regex("[-+]?(?:[0-9]+(?:[.][0-9]*)?|[.][0-9]+)")
