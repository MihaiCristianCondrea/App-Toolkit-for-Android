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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileCatalogue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.constants.MeasureWorkspaceConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class ToolAccentMappersTest {
    @Test fun mapsEveryToolToItsAccent() {
        val expected = mapOf(
            ToolkitTileIds.COMPASS to ToolAccent.Teal,
            ToolkitTileIds.BUBBLE_LEVEL to ToolAccent.Teal,
            ToolkitTileIds.FLASH_DIMMER to ToolAccent.Gold,
            ToolkitTileIds.SOS to ToolAccent.Red,
            ToolkitTileIds.MORSE to ToolAccent.Red,
            ToolkitTileIds.WATER_EJECT to ToolAccent.Blue,
            ToolkitTileIds.BREATHING to ToolAccent.Orange,
            ToolkitTileIds.MATERIAL_COLORS to ToolAccent.Gold,
            ToolkitTileIds.RULER to ToolAccent.Gold,
            ToolkitTileIds.PROTRACTOR to ToolAccent.Gold,
            ToolkitTileIds.UNIT_CONVERTER to ToolAccent.Magenta,
            ToolkitTileIds.BILL_SPLITTER to ToolAccent.Magenta,
            ToolkitTileIds.COUNTER to ToolAccent.Gold,
            ToolkitTileIds.DIGIT_COUNTER to ToolAccent.Gold,
            ToolkitTileIds.REACTION_TEST to ToolAccent.Gold,
            ToolkitTileIds.DECISION_WHEEL to ToolAccent.Gold,
            ToolkitTileIds.RANDOM_NUMBER to ToolAccent.Gold,
            ToolkitTileIds.COIN_FLIP to ToolAccent.Gold,
            ToolkitTileIds.DICE_ROLL to ToolAccent.Gold,
            ToolkitTileIds.BELL to ToolAccent.Gold,
        )
        for ((id, accent) in expected) {
            assertEquals(accent, toolAccentOf(toolId = id), id)
        }
    }

    @Test fun fallsBackToGoldForAnUnknownTool() {
        assertEquals(ToolAccent.Gold, toolAccentOf(toolId = "not_a_tool"))
    }

    @Test fun mapsQuickToolsAndPlayCategoriesToTheirSectionAccents() {
        val categories = ToolkitTileCatalogue.CATEGORIES.toToolkitTileCategories()
        val expectedByCategoryId = mapOf(
            "sensors" to ToolAccent.Teal,
            "system" to ToolAccent.Gold,
            "sound" to ToolAccent.Blue,
            "wellbeing" to ToolAccent.Orange,
            "colors" to ToolAccent.Gold,
            "chance" to ToolAccent.Gold,
            "toys" to ToolAccent.Gold,
        )
        for ((categoryId, expectedAccent) in expectedByCategoryId) {
            val category = categories.first { it.id == categoryId }
            assertEquals(expectedAccent, category.accent, categoryId)
        }
    }

    @Test fun mapsMeasureSectionsToTheirSharedAccents() {
        val actual = MeasureWorkspaceConstants.SECTIONS.map { section ->
            sectionAccentOf(toolIds = section.toolIds)
        }
        assertEquals(
            listOf(ToolAccent.Gold, ToolAccent.Magenta, ToolAccent.Gold),
            actual,
        )
    }

    @Test fun fallsBackToGoldForMixedOrEmptySections() {
        assertEquals(ToolAccent.Gold, sectionAccentOf(toolIds = emptyList()))
        assertEquals(
            ToolAccent.Gold,
            sectionAccentOf(toolIds = listOf(ToolkitTileIds.COMPASS, ToolkitTileIds.WATER_EJECT)),
        )
    }
}
