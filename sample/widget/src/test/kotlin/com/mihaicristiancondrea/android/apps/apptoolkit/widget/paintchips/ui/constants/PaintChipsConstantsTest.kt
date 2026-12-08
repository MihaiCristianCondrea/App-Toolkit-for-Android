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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.constants

import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/** The widget grows the way Android 12's Paint Chips widget did. */
class PaintChipsConstantsTest {

    @Test
    fun `each step wider adds a palette, accent 1 first`() {
        assertEquals(
            listOf(
                listOf("A1"),
                listOf("N1", "A1"),
                listOf("N1", "A1", "A2"),
                listOf("N1", "N2", "A1", "A2"),
                listOf("N1", "N2", "A1", "A2", "A3"),
            ),
            PaintChipsConstants.PALETTES_BY_COLUMNS.map { palettes -> palettes.map(SystemPalette::label) },
        )
    }

    @Test
    fun `each step taller adds tones around 500, up to all thirteen`() {
        assertEquals(
            mapOf(
                1 to listOf(500),
                3 to listOf(300, 500, 700),
                5 to listOf(100, 300, 500, 700, 900),
                13 to listOf(0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000),
            ),
            PaintChipsConstants.SHADES_BY_ROWS.mapValues { (_, shades) -> shades.map(SystemShade::value) },
        )
    }

    @Test
    fun `sixteen sizes, five widths by three heights, then every colour from 300 by 300 dp`() {
        val breakpoints = PaintChipsConstants.BREAKPOINTS

        assertEquals(16, breakpoints.size)
        assertEquals(16, breakpoints.map { it.minWidthDp to it.minHeightDp }.toSet().size)
        listOf(50f to 1, 120f to 3, 250f to 5).forEachIndexed { row, (height, rows) ->
            listOf(50f, 100f, 150f, 200f, 250f).forEachIndexed { column, width ->
                val breakpoint = breakpoints[row * 5 + column]
                assertEquals(width, breakpoint.minWidthDp)
                assertEquals(height, breakpoint.minHeightDp)
                assertEquals(column + 1, breakpoint.grid.palettes.size)
                assertEquals(rows, breakpoint.grid.shades.size)
            }
        }
        val full = breakpoints.last()
        assertEquals(300f to 300f, full.minWidthDp to full.minHeightDp)
        assertEquals(SystemPalette.entries, full.grid.palettes)
        assertEquals(SystemShade.entries, full.grid.shades)
        assertEquals(65, full.grid.palettes.size * full.grid.shades.size)
    }
}
