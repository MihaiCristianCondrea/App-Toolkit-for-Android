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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.formatters

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.formatters.formatRelativeDate
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.util.Locale

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class RelativeDateFormatterTest {
    private val today: LocalDate = LocalDate.of(2026, 1, 1)

    @Test
    fun `recent days are named in the language, across a new year too`() {
        assertEquals("Today", format(today))
        assertEquals("Yesterday", format(today.minusDays(1)))
        assertEquals("Heute", format(today, Locale.GERMANY))
        assertEquals("Ieri", format(today.minusDays(1), Locale.forLanguageTag("ro-RO")))
    }

    @Test
    fun `other days keep their date, with the year only when it is another one`() {
        val summer = LocalDate.of(2026, 7, 4)

        assertEquals("Sat, Jul 4", formatRelativeDate(date = summer, today = LocalDate.of(2026, 12, 29), locale = Locale.US))
        assertEquals("Jul 4, 2026", formatRelativeDate(date = summer, today = LocalDate.of(2027, 1, 1), locale = Locale.US))
    }

    private fun format(date: LocalDate, locale: Locale = Locale.US): String =
        formatRelativeDate(date = date, today = today, locale = locale)
}
