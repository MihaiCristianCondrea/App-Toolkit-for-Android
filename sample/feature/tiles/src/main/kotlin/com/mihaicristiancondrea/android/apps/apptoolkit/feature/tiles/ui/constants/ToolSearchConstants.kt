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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds

/** What a search that finds no tool offers, and the picture above it. */
internal object ToolSearchConstants {
    const val SUGGESTION_COUNT: Int = 4

    /** A misspelt word may differ by this many letters, up to [SHORT_QUERY_LENGTH] letters and beyond. */
    const val SHORT_QUERY_SLIPS: Int = 1
    const val LONG_QUERY_SLIPS: Int = 2
    const val SHORT_QUERY_LENGTH: Int = 4

    /** Shorter words, such as "of", are never taken for a misspelt search. */
    const val SHORTEST_WORD_LENGTH: Int = 3

    val WORD_SEPARATORS: Regex = Regex("[^\\p{L}\\p{N}]+")

    const val AD_CACHE_KEY: String = "tool_search_nothing_found"

    /** The tools the magnifying glass looks through, in rows. The missing one is the empty place in the middle. */
    val PICTURE_ROWS: List<List<String?>> = listOf(
        listOf(
            ToolkitTileIds.COUNTER, ToolkitTileIds.FLASH_DIMMER, ToolkitTileIds.BREATHING,
            ToolkitTileIds.SOS, ToolkitTileIds.COIN_FLIP, ToolkitTileIds.UNIT_CONVERTER,
        ),
        listOf(
            ToolkitTileIds.RULER, ToolkitTileIds.COMPASS, null,
            ToolkitTileIds.WATER_EJECT, ToolkitTileIds.MATERIAL_COLORS,
        ),
        listOf(
            ToolkitTileIds.BILL_SPLITTER, ToolkitTileIds.DICE_ROLL, ToolkitTileIds.BUBBLE_LEVEL,
            ToolkitTileIds.DECISION_WHEEL, ToolkitTileIds.PROTRACTOR, ToolkitTileIds.REACTION_TEST,
        ),
    )

    /** One look at the tools on both sides of the empty place, and how long the glass rests before the first. */
    const val LOOK_DURATION_MILLIS: Int = 8_000
    const val LOOK_DELAY_MILLIS: Int = 1_200
}
