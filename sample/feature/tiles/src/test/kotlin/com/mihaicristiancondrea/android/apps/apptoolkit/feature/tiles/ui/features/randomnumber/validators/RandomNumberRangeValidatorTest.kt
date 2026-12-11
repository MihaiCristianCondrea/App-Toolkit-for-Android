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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.validators

import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.Test

class RandomNumberRangeValidatorTest {

    @Test
    fun `whole-number bounds in order give the inclusive range`() {
        assertEquals(1L..6L, randomNumberRangeOrNull(minimum = "1", maximum = "6"))
        assertEquals(-5L..5L, randomNumberRangeOrNull(minimum = "-5", maximum = "5"))
        assertEquals(7L..7L, randomNumberRangeOrNull(minimum = "7", maximum = "7"))
        assertEquals(1L..10L, randomNumberRangeOrNull(minimum = " 1 ", maximum = "10"))
    }

    @Test
    fun `missing, non-integer, too large or reversed bounds give no range`() {
        assertNull(randomNumberRangeOrNull(minimum = "", maximum = "6"))
        assertNull(randomNumberRangeOrNull(minimum = "1", maximum = "six"))
        assertNull(randomNumberRangeOrNull(minimum = "1.5", maximum = "6"))
        assertNull(randomNumberRangeOrNull(minimum = "1", maximum = "99999999999999999999"))
        assertNull(randomNumberRangeOrNull(minimum = "6", maximum = "1"))
    }
}
