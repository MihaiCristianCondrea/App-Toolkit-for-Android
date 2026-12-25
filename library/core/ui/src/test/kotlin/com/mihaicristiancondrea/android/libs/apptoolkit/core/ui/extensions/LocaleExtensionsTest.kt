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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.util.Locale

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class LocaleExtensionsTest {

    @Test
    fun `the week starts as the region has it and holds every day`() {
        mapOf("ro-RO" to DayOfWeek.MONDAY, "en-US" to DayOfWeek.SUNDAY, "ar-EG" to DayOfWeek.SATURDAY).forEach { (tag, first) ->
            val days = Locale.forLanguageTag(tag).weekDays

            assertEquals(tag, first, days.first())
            assertEquals(tag, DayOfWeek.entries.toSet(), days.toSet())
        }
    }
}
