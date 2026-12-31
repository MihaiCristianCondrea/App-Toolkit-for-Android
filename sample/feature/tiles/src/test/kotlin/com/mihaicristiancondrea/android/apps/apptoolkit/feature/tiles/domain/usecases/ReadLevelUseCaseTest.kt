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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.UpDirection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.LevelReading
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class ReadLevelUseCaseTest {
    private val readLevel = ReadLevelUseCase()

    /** A phone on its back with its left side or its top raised by that many degrees. */
    private fun lying(left: Double = 0.0, top: Double = 0.0) = UpDirection(
        x = -sin(Math.toRadians(left)).toFloat(),
        y = sin(Math.toRadians(top)).toFloat(),
        z = (cos(Math.toRadians(left)) * cos(Math.toRadians(top))).toFloat(),
    )

    /** An upright phone turned clockwise, as seen from the front, by that many degrees. */
    private fun upright(clockwise: Double) = UpDirection(
        x = -sin(Math.toRadians(clockwise)).toFloat(),
        y = cos(Math.toRadians(clockwise)).toFloat(),
        z = 0f,
    )

    private fun read(up: UpDirection, last: LevelReading = LevelReading()) = readLevel(up = up, last = last)

    @Test
    fun `a phone on its back is level up to half a degree in each direction`() {
        val flat = read(lying(left = 0.4, top = -0.4))
        assertTrue(flat.level)
        assertFalse(flat.standing)

        val tilted = read(lying(left = 4.0, top = -0.2))
        assertEquals(4f, tilted.side, 0.01f)
        assertEquals(-0.2f, tilted.front, 0.01f)
        assertFalse(tilted.sideLevel)
        assertTrue(tilted.frontLevel)
        assertFalse(tilted.level)
    }

    @Test
    fun `a level side does not flicker at the limit`() {
        val almost = lying(left = 0.55)

        assertFalse(read(almost).sideLevel)
        assertTrue(read(almost, last = read(lying())).sideLevel)
        assertFalse(read(lying(left = 0.7), last = read(lying())).sideLevel)
    }

    @Test
    fun `a standing phone is measured from the edge it stands on`() {
        for (edge in listOf(0.0, 90.0, 180.0, 270.0)) {
            val reading = read(upright(clockwise = edge + 3.0))
            assertTrue(reading.standing)
            assertEquals(3f, reading.side, 0.01f)
            assertEquals(0f, reading.front, 0.01f)
            assertTrue(read(upright(clockwise = edge)).level)
        }
    }

    @Test
    fun `down points to the lower side of a standing phone`() {
        val turned = read(upright(clockwise = 90.0))

        assertEquals(1f, turned.downX, 0.01f)
        assertEquals(0f, turned.downY, 0.01f)
    }

    @Test
    fun `a phone that lies flat keeps the last way down`() {
        val reading = read(UpDirection(x = 0f, y = 0f, z = 1f), last = LevelReading(downX = 0.6f, downY = 0.8f))

        assertEquals(0.6f, reading.downX)
        assertEquals(0.8f, reading.downY)
    }

    @Test
    fun `between lying and standing the phone stays what it was`() {
        val halfway = lying(top = 45.0)
        val standing = read(upright(clockwise = 0.0))

        assertFalse(read(halfway).standing)
        assertTrue(read(halfway, last = standing).standing)
        assertTrue(read(lying(top = 60.0)).standing)
        assertFalse(read(lying(top = 30.0), last = standing).standing)
    }
}
