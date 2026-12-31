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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.transformers

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.AmountParts
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AmountPartsTransformerTest {

    @Test
    fun `the unit stays on the side the language writes it, with its space`() {
        assertEquals(AmountParts(before = "", number = "1,36", after = "\u00A0GB"), splitAmount("1,36\u00A0GB"))
        assertEquals(AmountParts(before = "", number = "42", after = "%"), splitAmount("42%"))
        assertEquals(AmountParts(before = "%", number = "42", after = ""), splitAmount("%42"))
        assertEquals(AmountParts(before = "", number = "٢٦٫٤", after = " غيغابايت"), splitAmount("\u200F٢٦٫٤ غيغابايت\u200F"))
    }

    @Test
    fun `a text without a digit is all number`() {
        assertEquals(AmountParts(before = "", number = "Unknown", after = ""), splitAmount("Unknown"))
        assertEquals(AmountParts(before = "", number = "", after = ""), splitAmount(""))
    }
}
