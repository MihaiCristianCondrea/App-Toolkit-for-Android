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


package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolSearchWorkspace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.transformers.searchTools
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.TileIconBadge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolkitToolBottomSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolWorkspace
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.PreferenceItemDefaults
import kotlinx.collections.immutable.ImmutableList

/**
 * Shows the workspace [overview] for a blank [query], retaining its saveable UI state across
 * searches. Active queries use the available [catalogue] and open tools in the current [workspace].
 * [onEvent] handles catalogue retries and Quick Settings requests.
 */
@Composable
internal fun ToolWorkspaceSearch(
    query: String,
    catalogue: Loadable<ImmutableList<ToolkitTileCategory>>,
    workspace: String,
    padding: PaddingValues,
    onEvent: (ToolkitTilesEvent) -> Unit,
    onAddPaintChipsWidget: (() -> Boolean)? = null,
    overview: @Composable () -> Unit,
) {
    val overviewState = rememberSaveableStateHolder()
    if (query.isBlank()) {
        overviewState.SaveableStateProvider(key = "overview", content = overview)
        return
    }

    ScreenStateHandler(
        state = catalogue,
        contentPadding = padding,
        onRetry = { onEvent(ToolkitTilesEvent.Load) },
        showAd = false,
    ) { ready ->
        val resources = LocalResources.current
        val locales = LocalConfiguration.current.locales
        val results = remember(ready.value, query, resources, locales) {
            ready.value.searchTools(query = query, text = resources::getString)
        }
        val focusManager = LocalFocusManager.current
        val keyboard = LocalSoftwareKeyboardController.current
        var openedId by rememberSaveable { mutableStateOf<String?>(null) }

        ToolWorkspace(
            padding = padding,
            modifier = Modifier.testTag("workspace_search_results"),
        ) {
            if (results.isEmpty()) {
                Text(text = stringResource(id = R.string.tiles_filter_empty))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall)) {
                    results.forEachIndexed { index, tile ->
                        SegmentedListItem(
                            onClick = {
                                focusManager.clearFocus()
                                keyboard?.hide()
                                openedId = tile.id
                            },
                            shapes = PreferenceItemDefaults.segmentedShapes(index = index, count = results.size),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_result_${tile.id}"),
                            leadingContent = { TileIconBadge(icon = tile.icon, accent = tile.accent) },
                            supportingContent = { Text(text = stringResource(id = tile.summaryResId)) },
                            content = { Text(text = stringResource(id = tile.titleResId)) },
                        )
                    }
                }
            }
        }

        val opened = results.firstOrNull { it.id == openedId }
        if (opened != null) {
            CompositionLocalProvider(LocalToolSearchWorkspace provides workspace) {
                ToolkitToolBottomSheet(
                    tile = opened,
                    onClose = { openedId = null },
                    onAddPaintChipsWidget = onAddPaintChipsWidget,
                    onAddTile = { onEvent(ToolkitTilesEvent.AddTileClicked(requestKey = opened.requestKey)) },
                    onSetupTile = { onEvent(ToolkitTilesEvent.TileSetupClicked(tileId = opened.id)) },
                )
            }
        }
    }
}
