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

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class MorseCodeFormatterTest {

    @Test
    fun `dots and dashes are drawn as middle dots and minus signs`() {
        assertEquals("\u00B7\u2060\u00B7\u2060\u00B7 \u2212\u2060\u2212\u2060\u2212 \u00B7\u2060\u00B7\u2060\u00B7", formatMorseCode("... --- ..."))
    }

    @Test
    fun `a line can break only between characters and around word separators`() {
        val formatted = formatMorseCode(".... .. / - .... . .-. .")
        val breaks = formatted.split(' ')

        assertEquals(listOf("\u00B7\u00B7\u00B7\u00B7", "\u00B7\u00B7", "/", "\u2212", "\u00B7\u00B7\u00B7\u00B7", "\u00B7", "\u00B7\u2212\u00B7", "\u00B7"), breaks.map { it.replace("\u2060", "") })
        // Within a character, a word joiner sits between every two symbols.
        assertEquals("\u00B7\u2060\u2212", formatMorseCode(".-"))
    }

    @Test
    fun `an empty code stays empty`() {
        assertEquals("", formatMorseCode(""))
    }
}
