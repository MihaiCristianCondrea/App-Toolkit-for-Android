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
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.constants.MeasureWorkspaceConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toWorkspaceToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toWorkspaceToolkitTiles
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import org.junit.jupiter.api.Test

class WorkspaceToolsTransformerTest {

    @Test
    fun `workspaceTools falls back to default tiles while categories are loading`() {
        val state = ToolkitTilesUiState(categories = Loadable.Loading)

        assertEquals(
            MeasureWorkspaceConstants.TOOL_IDS.toWorkspaceToolkitTiles(),
            state.workspaceTools(toolIds = MeasureWorkspaceConstants.TOOL_IDS),
        )
    }

    @Test
    fun `workspaceTools prefers loaded catalog tiles and keeps workspace order`() {
        val loadedCounter = ToolkitTileIds.COUNTER.toWorkspaceToolkitTile()
            .copy(status = ToolkitTileStatus.Added)
        val state = ToolkitTilesUiState(
            categories = Loadable.Ready(
                value = persistentListOf(
                    ToolkitTileCategory(
                        id = "measure",
                        titleResId = 1,
                        icon = ToolkitTileIcon.Ruler,
                        tiles = persistentListOf(loadedCounter),
                    ),
                ),
            ),
        )

        val resolved = state.workspaceTools(toolIds = MeasureWorkspaceConstants.TOOL_IDS)

        assertEquals(MeasureWorkspaceConstants.TOOL_IDS, resolved.map { it.id })
        assertEquals(ToolkitTileStatus.Added, resolved.single { it.id == ToolkitTileIds.COUNTER }.status)
        assertEquals(ToolkitTileStatus.Available, resolved.single { it.id == ToolkitTileIds.RULER }.status)
    }
}
