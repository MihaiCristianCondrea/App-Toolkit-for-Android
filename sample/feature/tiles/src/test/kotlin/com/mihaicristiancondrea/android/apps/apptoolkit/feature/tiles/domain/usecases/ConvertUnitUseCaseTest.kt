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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ConversionUnit
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ConvertUnitUseCaseTest {
    private val convertUnit = ConvertUnitUseCase()

    @Test
    fun `localized digits and decimal marks produce the same measurement`() {
        val inputs = listOf(
            "12.5",
            "12,5",
            "١٢٫٥",
            "۱۲٫۵",
            "१२.५",
            "১২.৫",
            "１２.５",
        )
        for (input in inputs) {
            assertEquals("1250", convertUnit(input, ConversionUnit.Metre, ConversionUnit.Centimetre), input)
        }
    }

    @Test
    fun `localized negative temperatures retain their sign`() {
        assertEquals("14", convertUnit("−١٠٫٠", ConversionUnit.Celsius, ConversionUnit.Fahrenheit))
        assertNull(convertUnit("−٣٠٠", ConversionUnit.Celsius, ConversionUnit.Kelvin))
    }

    @Test
    fun `grouped and mixed separator input is rejected instead of changing its value`() {
        val inputs = listOf(
            "١٬٢٣٤",
            "1,234.5",
            "1.234,5",
            "1 234",
            "1,234,567",
            "١٢٫٥٫٠",
        )
        for (input in inputs) {
            assertNull(convertUnit(input, ConversionUnit.Metre, ConversionUnit.Centimetre), input)
        }
    }

    @Test
    fun `unit conversion converts exact SI, Fahrenheit, and rejects below absolute zero`() {
        val convertUnit = ConvertUnitUseCase()

        assertEquals("100", convertUnit("1", ConversionUnit.Metre, ConversionUnit.Centimetre))
        assertEquals("32", convertUnit("0", ConversionUnit.Celsius, ConversionUnit.Fahrenheit))
        assertEquals("100", convertUnit("212", ConversionUnit.Fahrenheit, ConversionUnit.Celsius))
        assertEquals("1000", convertUnit("1,0", ConversionUnit.Kilobyte, ConversionUnit.Byte))
        assertNull(convertUnit("-300", ConversionUnit.Celsius, ConversionUnit.Kelvin))
        assertNull(convertUnit("abc", ConversionUnit.Metre, ConversionUnit.Foot))
    }
}
