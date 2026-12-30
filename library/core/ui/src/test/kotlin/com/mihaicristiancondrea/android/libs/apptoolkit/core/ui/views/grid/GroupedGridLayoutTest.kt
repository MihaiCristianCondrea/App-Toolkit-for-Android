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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.grid

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.groupedGridRows
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.grid.GroupedGridCorners
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GroupedGridLayoutTest {

    @Test
    fun `a single cell is its own group and rounds all four corners`() {
        val rows = groupedGridRows(itemCount = 1, columns = 2)

        assertEquals(1, rows.size)
        val corners = rows.single().cells.single().corners
        assertEquals(GroupedGridCorners(true, true, true, true), corners)
    }

    @Test
    fun `a single row of cells carries all the outer corners`() {
        val rows = groupedGridRows(itemCount = 2, columns = 2)

        assertEquals(1, rows.size)
        assertEquals(GroupedGridCorners(true, false, true, false), rows[0].cells[0].corners)
        assertEquals(GroupedGridCorners(false, true, false, true), rows[0].cells[1].corners)
    }

    @Test
    fun `a short last row shares its width and rounds both of its outer corners`() {
        val rows = groupedGridRows(itemCount = 3, columns = 2)

        assertEquals(listOf(2, 1), rows.map { it.cells.size })
        assertEquals(GroupedGridCorners(false, false, true, true), rows[1].cells.single().corners)
    }

    @Test
    fun `every planned cell points at an item the caller supplied`() {
        val rows = groupedGridRows(itemCount = 7, columns = 3)
        val itemIndices = rows.flatMap { row -> row.cells.map { it.itemIndex } }

        assertEquals((0 until 7).toList(), itemIndices)
    }

    @Test
    fun `an empty grid plans nothing`() {
        assertTrue(groupedGridRows(0, 2).isEmpty())
        assertTrue(groupedGridRows(4, 0).isEmpty())
    }
}
