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

import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class ToolNumberTransformerTest {

    @Test
    fun `toToolDecimalOrNull normalizes decimal marks, Unicode digits and minus signs`() {
        assertAll(
            { assertEquals(BigDecimal("12.5"), toToolDecimalOrNull(input = " 12.5 ")) },
            { assertEquals(BigDecimal("12.5"), toToolDecimalOrNull(input = "12,5")) },
            { assertEquals(BigDecimal("12.5"), toToolDecimalOrNull(input = "١٢٫٥")) },
            { assertEquals(BigDecimal("-10.25"), toToolDecimalOrNull(input = "−١٠٫٢٥")) },
            { assertEquals(BigDecimal(".5"), toToolDecimalOrNull(input = ",5")) },
            { assertEquals(BigDecimal("1".repeat(64)), toToolDecimalOrNull(input = "1".repeat(64))) },
        )
    }

    @Test
    fun `toToolDecimalOrNull rejects grouped, malformed or overly long input`() {
        assertAll(
            { assertNull(toToolDecimalOrNull(input = "")) },
            { assertNull(toToolDecimalOrNull(input = "1,234.5")) },
            { assertNull(toToolDecimalOrNull(input = "1e3")) },
            { assertNull(toToolDecimalOrNull(input = "NaN")) },
            { assertNull(toToolDecimalOrNull(input = "1".repeat(65))) },
        )
    }

    @Test
    fun `toToolLongOrNull parses localized integers and rejects invalid or overly long input`() {
        assertAll(
            { assertEquals(42L, toToolLongOrNull(input = " ٤٢ ")) },
            { assertEquals(-7L, toToolLongOrNull(input = "−٧")) },
            { assertNull(toToolLongOrNull(input = "12.5")) },
            { assertNull(toToolLongOrNull(input = "9223372036854775808")) },
            { assertNull(toToolLongOrNull(input = "1".repeat(65))) },
        )
    }
}
