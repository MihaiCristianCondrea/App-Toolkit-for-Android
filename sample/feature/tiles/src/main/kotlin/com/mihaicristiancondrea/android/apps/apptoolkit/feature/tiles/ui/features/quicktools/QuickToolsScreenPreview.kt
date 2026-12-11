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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileCatalogue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTileCategories
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

@Preview(showBackground = true)
@Composable
private fun QuickToolsScreenContentPreview() {
    MaterialTheme {
        Surface {
            QuickToolsScreenContent(
                state = ToolkitTilesUiState(
                    categories = Loadable.Ready(
                        value = persistentListOf(
                            ToolkitTileCategory(
                                id = "sensors",
                                titleResId = android.R.string.unknownName,
                                icon = ToolkitTileIcon.Compass,
                                tiles = persistentListOf(
                                    ToolkitTile(
                                        id = "level",
                                        titleResId = android.R.string.unknownName,
                                        summaryResId = android.R.string.unknownName,
                                        icon = ToolkitTileIcon.Level,
                                        status = ToolkitTileStatus.Available,
                                    ),
                                    ToolkitTile(
                                        id = "compass",
                                        titleResId = android.R.string.unknownName,
                                        summaryResId = android.R.string.unknownName,
                                        icon = ToolkitTileIcon.Compass,
                                        status = ToolkitTileStatus.NotAdded,
                                    ),
                                ),
                            ),
                        ),
                    ),
                    expandedCategoryIds = persistentSetOf("sensors"),
                ),
                contentPadding = PaddingValues(),
                onEvent = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuickToolsScreenContentLoadingPreview() {
    MaterialTheme {
        QuickToolsScreenContent(
            state = ToolkitTilesUiState(categories = Loadable.Loading),
            contentPadding = PaddingValues(),
            onEvent = {},
        )
    }
}

/** Shows a tool result from another workspace. */
@Preview(showBackground = true)
@Composable
private fun PreviewUniversalSearchInQuickTools() {
    val catalogue = Loadable.Ready(value = ToolkitTileCatalogue.CATEGORIES.toToolkitTileCategories())
    MaterialTheme {
        Surface {
            QuickToolsScreenContent(
                state = ToolkitTilesUiState(categories = catalogue),
                contentPadding = PaddingValues(),
                onEvent = {},
                searchQuery = "dice",
            )
        }
    }
}
