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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.constants.MeasureWorkspaceConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.constants.PlayWorkspaceConstants
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class WorkspaceToolMappersTest {

    @Test
    fun `toWorkspaceToolkitTiles preserves Measure ordering, availability and request keys`() {
        val measureTools = MeasureWorkspaceConstants.TOOL_IDS.toWorkspaceToolkitTiles()

        assertAll(
            {
                assertEquals(
                    listOf(
                        ToolkitTileIds.RULER,
                        ToolkitTileIds.PROTRACTOR,
                        ToolkitTileIds.UNIT_CONVERTER,
                        ToolkitTileIds.BILL_SPLITTER,
                        ToolkitTileIds.COUNTER,
                        ToolkitTileIds.DIGIT_COUNTER,
                        ToolkitTileIds.REACTION_TEST,
                    ),
                    measureTools.map { it.id },
                )
            },
            { assertTrue(measureTools.all { it.status == ToolkitTileStatus.Available }) },
            { assertTrue(measureTools.all { it.titleResId != 0 && it.summaryResId != 0 }) },
            {
                assertEquals(
                    mapOf(
                        ToolkitTileIds.RULER to null,
                        ToolkitTileIds.PROTRACTOR to null,
                        ToolkitTileIds.UNIT_CONVERTER to null,
                        ToolkitTileIds.BILL_SPLITTER to null,
                        ToolkitTileIds.COUNTER to ToolkitTileIds.COUNTER,
                        ToolkitTileIds.DIGIT_COUNTER to null,
                        ToolkitTileIds.REACTION_TEST to null,
                    ),
                    measureTools.associate { it.id to it.requestKey },
                )
            },
        )
    }

    @Test
    fun `toWorkspaceToolkitTiles preserves Play ordering, availability and request keys`() {
        val playTools = PlayWorkspaceConstants.TOOL_IDS.toWorkspaceToolkitTiles()

        assertAll(
            {
                assertEquals(
                    listOf(
                        ToolkitTileIds.DECISION_WHEEL,
                        ToolkitTileIds.RANDOM_NUMBER,
                        ToolkitTileIds.COIN_FLIP,
                        ToolkitTileIds.DICE_ROLL,
                        ToolkitTileIds.BELL,
                    ),
                    playTools.map { it.id },
                )
            },
            { assertTrue(playTools.all { it.status == ToolkitTileStatus.Available }) },
            { assertTrue(playTools.all { it.titleResId != 0 && it.summaryResId != 0 }) },
            {
                assertEquals(
                    mapOf(
                        ToolkitTileIds.DECISION_WHEEL to null,
                        ToolkitTileIds.RANDOM_NUMBER to null,
                        ToolkitTileIds.COIN_FLIP to ToolkitTileIds.COIN_FLIP,
                        ToolkitTileIds.DICE_ROLL to ToolkitTileIds.DICE_ROLL,
                        ToolkitTileIds.BELL to null,
                    ),
                    playTools.associate { it.id to it.requestKey },
                )
            },
        )
    }
}
