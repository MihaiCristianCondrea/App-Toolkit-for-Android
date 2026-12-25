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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.formatters

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.Locale

class PercentFormatterTest {

    @Test
    fun `the sign and spacing follow the language`() {
        assertEquals("42%", formatPercent(percent = 42, locale = Locale.US))
        assertEquals("42\u00A0%", formatPercent(percent = 42, locale = Locale.GERMANY))
        assertEquals("%42", formatPercent(percent = 42, locale = Locale.forLanguageTag("tr-TR")))
    }

    @Test
    fun `a small share keeps a decimal and never reads as zero`() {
        assertEquals("0%", formatShare(share = 0f, locale = Locale.US))
        assertEquals("<0.1%", formatShare(share = 0.0004f, locale = Locale.US))
        assertEquals("0.4%", formatShare(share = 0.004f, locale = Locale.US))
        assertEquals("33%", formatShare(share = 0.334f, locale = Locale.US))
    }
}
