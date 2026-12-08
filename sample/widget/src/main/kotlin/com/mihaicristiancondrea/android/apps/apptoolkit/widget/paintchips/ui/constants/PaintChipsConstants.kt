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
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.models.PaintChipsBreakpoint
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.models.PaintChipsGrid

/**
 * How the Paint Chips widget grows, as Android 12's Easter egg widget did: each step wider adds a
 * palette and each step taller adds tones around 500, until the largest size shows all 65 colours.
 */
internal object PaintChipsConstants {
    /** The palettes shown with one to five columns: accent 1 first, then the neutrals and accents. */
    val PALETTES_BY_COLUMNS: List<List<SystemPalette>> = listOf(
        listOf(SystemPalette.ACCENT1),
        listOf(SystemPalette.NEUTRAL1, SystemPalette.ACCENT1),
        listOf(SystemPalette.NEUTRAL1, SystemPalette.ACCENT1, SystemPalette.ACCENT2),
        listOf(SystemPalette.NEUTRAL1, SystemPalette.NEUTRAL2, SystemPalette.ACCENT1, SystemPalette.ACCENT2),
        SystemPalette.entries,
    )

    /** The tones shown with one, three or five rows, centred on 500. */
    val SHADES_BY_ROWS: Map<Int, List<SystemShade>> = mapOf(
        1 to listOf(SystemShade.S500),
        3 to listOf(SystemShade.S300, SystemShade.S500, SystemShade.S700),
        5 to listOf(SystemShade.S100, SystemShade.S300, SystemShade.S500, SystemShade.S700, SystemShade.S900),
        SystemShade.entries.size to SystemShade.entries,
    )

    /** The widths, in dp, from which one to five columns are shown. */
    val COLUMN_WIDTHS_DP: List<Float> = listOf(50f, 100f, 150f, 200f, 250f)

    /** The heights, in dp, from which one, three or five rows are shown. */
    val ROW_HEIGHTS_DP: Map<Int, Float> = mapOf(1 to 50f, 3 to 120f, 5 to 250f)

    /** The smallest size, in dp, at which every colour is shown. */
    const val FULL_GRID_SIZE_DP: Float = 300f

    /**
     * Every layout the launcher can choose from: five widths by three heights, then the full grid.
     * Sixteen sizes, the most a responsive `RemoteViews` accepts.
     */
    val BREAKPOINTS: List<PaintChipsBreakpoint> = ROW_HEIGHTS_DP.flatMap { (rows, heightDp) ->
        COLUMN_WIDTHS_DP.mapIndexed { index, widthDp ->
            PaintChipsBreakpoint(
                minWidthDp = widthDp,
                minHeightDp = heightDp,
                grid = PaintChipsGrid(
                    palettes = PALETTES_BY_COLUMNS[index],
                    shades = SHADES_BY_ROWS.getValue(rows),
                ),
            )
        }
    } + PaintChipsBreakpoint(
        minWidthDp = FULL_GRID_SIZE_DP,
        minHeightDp = FULL_GRID_SIZE_DP,
        grid = PaintChipsGrid(palettes = SystemPalette.entries, shades = SystemShade.entries),
    )
}
