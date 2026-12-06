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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.styles

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class PlayChanceCornersTest {

    private val outer = RoundedCornerShape(size = 28.dp)
    private val inner = RoundedCornerShape(size = 8.dp)

    @Test
    fun `chanceRowShape rounds only outer edges for first, middle and last rows`() {
        val first = chanceRowShape(index = 0, count = 3, outer = outer, inner = inner)
        val middle = chanceRowShape(index = 1, count = 3, outer = outer, inner = inner)
        val last = chanceRowShape(index = 2, count = 3, outer = outer, inner = inner)

        assertEquals(
            RoundedCornerShape(
                topStart = outer.topStart,
                topEnd = outer.topEnd,
                bottomEnd = inner.bottomEnd,
                bottomStart = inner.bottomStart,
            ),
            first,
        )
        assertEquals(inner, middle)
        assertEquals(
            RoundedCornerShape(
                topStart = inner.topStart,
                topEnd = inner.topEnd,
                bottomEnd = outer.bottomEnd,
                bottomStart = outer.bottomStart,
            ),
            last,
        )
    }

    @Test
    fun `chancePairCellShape preserves outer bottom corners and uses inner seams between cells`() {
        val lastRow = chanceRowShape(index = 2, count = 3, outer = outer, inner = inner)
        val left = chancePairCellShape(index = 0, lastIndex = 1, rowShape = lastRow, inner = inner)
        val right = chancePairCellShape(index = 1, lastIndex = 1, rowShape = lastRow, inner = inner)

        assertEquals(
            RoundedCornerShape(
                topStart = inner.topStart,
                topEnd = inner.topEnd,
                bottomEnd = inner.bottomEnd,
                bottomStart = outer.bottomStart,
            ),
            left,
        )
        assertEquals(
            RoundedCornerShape(
                topStart = inner.topStart,
                topEnd = inner.topEnd,
                bottomEnd = outer.bottomEnd,
                bottomStart = inner.bottomStart,
            ),
            right,
        )
    }
}
