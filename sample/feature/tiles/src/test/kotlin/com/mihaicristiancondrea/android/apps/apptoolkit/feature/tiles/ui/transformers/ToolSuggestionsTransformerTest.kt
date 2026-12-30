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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.transformers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import kotlinx.collections.immutable.persistentListOf
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class ToolSuggestionsTransformerTest {

    /** String resources stand in as ids; the test resolves them from this table. */
    private val text = mapOf(
        0 to "Tools", 1 to "Compass", 2 to "Bubble Level", 3 to "Morse & SOS", 4 to "Ruler", 5 to "Tip & Bill Splitter", 6 to "Muzică",
    )

    private fun tile(id: String, title: Int) = ToolkitTile(id, title, 0, ToolkitTileIcon.Level, ToolkitTileStatus.Available)

    private val catalog = persistentListOf(
        ToolkitTileCategory(
            "sensors", 0, ToolkitTileIcon.Level,
            persistentListOf(tile(ToolkitTileIds.COMPASS, 1), tile(ToolkitTileIds.BUBBLE_LEVEL, 2), tile(ToolkitTileIds.SOS, 3), tile(ToolkitTileIds.MORSE, 3)),
        ),
        ToolkitTileCategory(
            "measure", 0, ToolkitTileIcon.Ruler,
            persistentListOf(tile(ToolkitTileIds.RULER, 4), tile(ToolkitTileIds.BILL_SPLITTER, 5), tile("music", 6)),
        ),
    )
    private val measure = listOf(ToolkitTileIds.RULER, ToolkitTileIds.BILL_SPLITTER, "not_on_this_phone")

    private fun suggest(query: String, tools: List<String> = measure) =
        catalog.suggestTools(query = query, workspaceTools = tools, text = text::getValue).map { it.id }

    @Test
    fun `a search that is close to no name offers the tab's tools in their order`() {
        assertEquals(listOf(ToolkitTileIds.RULER, ToolkitTileIds.BILL_SPLITTER), suggest("piano"))
    }

    @Test
    fun `a misspelt name comes first, from any tab`() {
        assertEquals(listOf(ToolkitTileIds.COMPASS, ToolkitTileIds.RULER, ToolkitTileIds.BILL_SPLITTER), suggest(" Compss "))
        assertEquals(listOf(ToolkitTileIds.BILL_SPLITTER, ToolkitTileIds.RULER), suggest("bilk"))
        assertEquals("music", suggest("muzca").first())
    }

    @Test
    fun `a short search allows one slip and a longer one two`() {
        assertEquals(ToolkitTileIds.RULER, suggest("rulr", tools = emptyList()).single())
        assertEquals(emptyList(), suggest("rlr", tools = emptyList()))
        assertEquals(ToolkitTileIds.COMPASS, suggest("cmpas", tools = emptyList()).single())
    }

    @Test
    fun `at most four tools, and the Morse alias is not one of them`() {
        val all = listOf(
            ToolkitTileIds.MORSE, ToolkitTileIds.SOS, ToolkitTileIds.COMPASS, ToolkitTileIds.BUBBLE_LEVEL, ToolkitTileIds.RULER, "music",
        )
        assertEquals(
            listOf(ToolkitTileIds.SOS, ToolkitTileIds.COMPASS, ToolkitTileIds.BUBBLE_LEVEL, ToolkitTileIds.RULER),
            suggest("piano", tools = all),
        )
    }
}
