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
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class ToolNumberParserTest {

    @Test
    fun `parseToolDecimalOrNull normalizes decimal marks, Unicode digits and minus signs`() {
        assertAll(
            { assertEquals(BigDecimal("12.5"), parseToolDecimalOrNull(input = " 12.5 ")) },
            { assertEquals(BigDecimal("12.5"), parseToolDecimalOrNull(input = "12,5")) },
            { assertEquals(BigDecimal("12.5"), parseToolDecimalOrNull(input = "١٢٫٥")) },
            { assertEquals(BigDecimal("-10.25"), parseToolDecimalOrNull(input = "−١٠٫٢٥")) },
            { assertEquals(BigDecimal(".5"), parseToolDecimalOrNull(input = ",5")) },
            { assertEquals(BigDecimal("1".repeat(64)), parseToolDecimalOrNull(input = "1".repeat(64))) },
        )
    }

    @Test
    fun `parseToolDecimalOrNull rejects grouped, malformed or overly long input`() {
        assertAll(
            { assertNull(parseToolDecimalOrNull(input = "")) },
            { assertNull(parseToolDecimalOrNull(input = "1,234.5")) },
            { assertNull(parseToolDecimalOrNull(input = "1e3")) },
            { assertNull(parseToolDecimalOrNull(input = "NaN")) },
            { assertNull(parseToolDecimalOrNull(input = "1".repeat(65))) },
        )
    }

    @Test
    fun `parseToolLongOrNull parses localized integers and rejects invalid or overly long input`() {
        assertAll(
            { assertEquals(42L, parseToolLongOrNull(input = " ٤٢ ")) },
            { assertEquals(-7L, parseToolLongOrNull(input = "−٧")) },
            { assertNull(parseToolLongOrNull(input = "12.5")) },
            { assertNull(parseToolLongOrNull(input = "9223372036854775808")) },
            { assertNull(parseToolLongOrNull(input = "1".repeat(65))) },
        )
    }
}
