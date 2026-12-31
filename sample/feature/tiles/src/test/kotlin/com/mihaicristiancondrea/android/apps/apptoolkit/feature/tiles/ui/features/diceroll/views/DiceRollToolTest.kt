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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.views

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.constants.DiceCubeConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.mappers.targetAnglesFor
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.models.DiceCubeFace
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DiceRollToolTest {

    @Test
    fun `targetAnglesFor returns expected rotations for each dice value`() {
        assertEquals(-90f to 0f, targetAnglesFor(1))
        assertEquals(0f to 0f, targetAnglesFor(2))
        assertEquals(0f to -90f, targetAnglesFor(3))
        assertEquals(0f to 90f, targetAnglesFor(4))
        assertEquals(0f to 180f, targetAnglesFor(5))
        assertEquals(90f to 0f, targetAnglesFor(6))
        assertEquals(0f to 0f, targetAnglesFor(7))
    }

    /** Opposite faces of a standard die add up to seven. */
    @Test
    fun `ConstantFaceNumbers mapping is stable and follows standard dice layout`() {
        assertEquals(1, DiceCubeConstants.FACE_NUMBERS[DiceCubeFace.Top])
        assertEquals(6, DiceCubeConstants.FACE_NUMBERS[DiceCubeFace.Bottom])
        assertEquals(2, DiceCubeConstants.FACE_NUMBERS[DiceCubeFace.Front])
        assertEquals(5, DiceCubeConstants.FACE_NUMBERS[DiceCubeFace.Back])
        assertEquals(3, DiceCubeConstants.FACE_NUMBERS[DiceCubeFace.Right])
        assertEquals(4, DiceCubeConstants.FACE_NUMBERS[DiceCubeFace.Left])

        assertEquals(
            7,
            DiceCubeConstants.FACE_NUMBERS.getValue(DiceCubeFace.Top) + DiceCubeConstants.FACE_NUMBERS.getValue(
                DiceCubeFace.Bottom
            )
        )
        assertEquals(
            7,
            DiceCubeConstants.FACE_NUMBERS.getValue(DiceCubeFace.Front) + DiceCubeConstants.FACE_NUMBERS.getValue(
                DiceCubeFace.Back
            )
        )
        assertEquals(
            7,
            DiceCubeConstants.FACE_NUMBERS.getValue(DiceCubeFace.Right) + DiceCubeConstants.FACE_NUMBERS.getValue(
                DiceCubeFace.Left
            )
        )
    }

    @Test
    fun `DiceFaceDefinitions cover all 6 faces`() {
        val faces = DiceCubeConstants.FACES.map { it.face }.toSet()
        assertEquals(6, faces.size)
        assertTrue(faces.contains(DiceCubeFace.Top))
        assertTrue(faces.contains(DiceCubeFace.Bottom))
        assertTrue(faces.contains(DiceCubeFace.Front))
        assertTrue(faces.contains(DiceCubeFace.Back))
        assertTrue(faces.contains(DiceCubeFace.Left))
        assertTrue(faces.contains(DiceCubeFace.Right))
    }
}
