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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelUnit
import java.util.Locale
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class TiltFormatterTest {

    private fun tilt(degrees: Float, locale: Locale = Locale.US) =
        LevelUnit.entries.map { unit -> formatTilt(degrees = degrees, unit = unit, locale = locale) }

    @Test
    fun `a tilt reads as an angle or as a rise`() {
        assertEquals(listOf("0.5°", "0.9%", "9", "0.10"), tilt(degrees = 0.5f))
        assertEquals(listOf("45.0°", "100.0%", "1000", "12.00"), tilt(degrees = -45f))
        assertEquals(listOf("0.0°", "0.0%", "0", "0.00"), tilt(degrees = -0.01f))
    }

    @Test
    fun `numbers are written the way the language does`() {
        assertEquals("4,2°", tilt(degrees = 4.2f, locale = Locale.forLanguageTag("ro-RO")).first())
        assertEquals("%7,3", tilt(degrees = 4.2f, locale = Locale.forLanguageTag("tr-TR"))[1])
    }
}
