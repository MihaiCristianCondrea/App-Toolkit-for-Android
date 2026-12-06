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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.transformers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.collections.immutable.persistentListOf
import org.junit.jupiter.api.Test

class QuickToolsCatalogTransformerTest {

    private val strings = mapOf(
        1 to "Sensors",
        2 to "Compass",
        3 to "Find north",
        4 to "Light & signals",
        5 to "Flashlight",
        6 to "Dim the torch",
        7 to "Measure",
        8 to "Ruler",
        9 to "Measure lengths",
        10 to "Chance",
        11 to "Dice",
        12 to "Roll a die",
        13 to "Toys",
        14 to "Bell",
        15 to "Ring a bell",
    )

    private fun category(
        id: String,
        titleResId: Int,
        tileId: String,
        tileTitleResId: Int,
        tileSummaryResId: Int,
    ): ToolkitTileCategory = ToolkitTileCategory(
        id = id,
        titleResId = titleResId,
        icon = ToolkitTileIcon.Compass,
        tiles = persistentListOf(
            ToolkitTile(
                id = tileId,
                titleResId = tileTitleResId,
                summaryResId = tileSummaryResId,
                icon = ToolkitTileIcon.Compass,
                status = ToolkitTileStatus.Available,
            ),
        ),
    )

    private val allCategories = listOf(
        category("sensors", 1, "compass", 2, 3),
        category("system", 4, "flash_dimmer", 5, 6),
        category("measure", 7, "ruler", 8, 9),
        category("chance", 10, "dice_roll", 11, 12),
        category("toys", 13, "bell", 14, 15),
    )

    @Test
    fun `quickToolsCategories excludes measure, chance and toys workspaces`() {
        val visible = allCategories.quickToolsCategories(query = "", text = strings::getValue)

        assertEquals(listOf("sensors", "system"), visible.map { it.id })
    }

    @Test
    fun `quickToolsCategories applies search only within Quick Tools categories`() {
        val visible = allCategories.quickToolsCategories(query = "north", text = strings::getValue)

        assertEquals(listOf("sensors"), visible.map { it.id })
        assertEquals(
            emptyList(),
            allCategories.quickToolsCategories(query = "bell", text = strings::getValue),
        )
    }

    @Test
    fun `quickToolsAdAfterCategoryId prefers system and falls back to sensors on torchless devices`() {
        val withSystem = allCategories.quickToolsCategories(query = "", text = strings::getValue)
        val withoutSystem = withSystem.filterNot { it.id == "system" }

        assertEquals("system", withSystem.quickToolsAdAfterCategoryId())
        assertEquals("sensors", withoutSystem.quickToolsAdAfterCategoryId())
        assertNull(emptyList<ToolkitTileCategory>().quickToolsAdAfterCategoryId())
    }
}
