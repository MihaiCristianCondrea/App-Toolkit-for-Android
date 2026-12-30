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

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class CountDigitsUseCaseTest {
    private val countDigits = CountDigitsUseCase()

    @Test
    fun `counts each digit of a text and leaves the rest out`() {
        val digits = countDigits("Flight RO 381 leaves at 07:45 from gate 12, and lands at 09:10.")

        assertEquals(listOf(3, 3, 1, 1, 1, 1, 0, 1, 1, 1), digits.counts)
        assertEquals(13, digits.total)
    }

    @Test
    fun `a digit of any script counts as the one it stands for`() {
        val digits = countDigits("٣ ۳ ३ ３ 𝟗")

        assertEquals(listOf(0, 0, 0, 4, 0, 0, 0, 0, 0, 1), digits.counts)
    }

    @Test
    fun `signs that contain a number are not digits`() {
        assertEquals(0, countDigits("½ ① Ⅳ ² 三").total)
    }

    @Test
    fun `shares compare each digit with the most frequent one`() {
        assertEquals(listOf(0.5f, 1f), countDigits("0 11").shares.take(2))
        assertEquals(List(size = 10) { 0f }, countDigits("").shares)
    }
}
