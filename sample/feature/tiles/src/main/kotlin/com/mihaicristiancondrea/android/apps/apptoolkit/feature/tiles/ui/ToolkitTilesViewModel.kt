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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ToolkitTilesConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory

import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.ToolkitTilesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.logQuickSettingsTileRequest
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ToolkitTilesOperationNames
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toAnalyticsOutcome
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTileCategories
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesFilter
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.logSelectContent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.UiText
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers.toFailed
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.LoggedScreenViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.UiMessage
import kotlinx.collections.immutable.mutate
import kotlinx.collections.immutable.toPersistentSet
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext

/**
 * Coordinates the static Toolkit Tiles catalog, filtering, and add-tile requests. Building the UI
 * models from the catalogue is its own CPU work, so that runs on the default dispatcher.
 */
class ToolkitTilesViewModel(
    private val toolkitTilesRepository: ToolkitTilesRepository,
    private val dispatchers: DispatcherProvider,
    telemetryRepository: TelemetryRepository,
) : LoggedScreenViewModel<ToolkitTilesUiState, ToolkitTilesEvent>(
    initialState = ToolkitTilesUiState(),
    telemetryRepository = telemetryRepository,
    screenName = AppScreenTracking.Screens.QUICK_TOOLS.name,
    viewModelName = "ToolkitTilesViewModel",
) {
    private var loadJob: Job? = null
    private var saveExpandedJob: Job? = null
    /** The `qs_tiles_added` user property last reported, so a re-emission does not set it again. */
    private var reportedTilesAdded: Int? = null

    init {
        onEvent(ToolkitTilesEvent.Load)
    }

    override fun handleEvent(event: ToolkitTilesEvent) {
        when (event) {
            ToolkitTilesEvent.Load -> loadTiles()
            ToolkitTilesEvent.Refresh -> refreshStatuses()
            is ToolkitTilesEvent.FilterSelected -> selectFilter(event.filter)
            is ToolkitTilesEvent.CategoryToggled -> toggleCategory(event.categoryId)
            is ToolkitTilesEvent.AddTileClicked -> handleAddTile(event.requestKey)
            ToolkitTilesEvent.TileRequestLaunched -> setState { copy(pendingTileRequest = null) }
            is ToolkitTilesEvent.TileRequestFinished ->
                handleTileRequestFinished(event.requestKey, event.result)
            is ToolkitTilesEvent.TileSetupClicked -> handleTileSetup(event.tileId)
        }
    }

    /**
     * Follows the catalogue and the expanded categories, and reports the Quick Settings tiles in the
     * panel whenever their number changes.
     */
    private fun loadTiles() {
        loadJob = loadJob.restart {
            setState { copy(categories = Loadable.Loading) }
            combine(
                toolkitTilesRepository.tileCategories(),
                toolkitTilesRepository.expandedCategoryIds,
            ) { categories, expandedCategoryIds ->
                withContext(dispatchers.default) {
                    categories.toToolkitTileCategories() to expandedCategoryIds.toPersistentSet()
                }
            }
                .collectReport(
                    action = ToolkitTilesOperationNames.LOAD_TILES,
                    onError = { error -> setState { copy(categories = error.toFailed(fallback = LoadFailedText)) } },
                ) { (categories, expandedCategoryIds) ->
                    reportQuickSettingsTiles(categories = categories)
                    setState {
                        copy(categories = Loadable.Ready(categories), expandedCategoryIds = expandedCategoryIds)
                    }
                }
        }
    }

    /**
     * Reports how many of the app's Quick Settings tiles are in the panel, as the `qs_tiles_added`
     * user property, whenever that number changes. Membership is what the tile services record
     * when System UI adds, starts or removes them, so it is known rather than guessed.
     */
    private fun reportQuickSettingsTiles(categories: List<ToolkitTileCategory>) {
        val added: Int = categories.sumOf { category -> category.tiles.count { tile -> tile.status == ToolkitTileStatus.Added } }
        if (added == reportedTilesAdded) return
        reportedTilesAdded = added
        telemetryRepository.setUserProperty(name = ToolGa4Contract.UserProperty.QS_TILES_ADDED, value = added.toString())
    }

    /**
     * Refreshes membership through the catalog flow so a later catalog emission cannot
     * overwrite the refreshed status.
     */
    private fun refreshStatuses() {
        toolkitTilesRepository.refreshTileCategories()
    }

    /**
     * The workspaces no longer offer filters or collapsible sections, so nothing sends these two
     * events and they report nothing; the cards' exposure says what people see.
     */
    private fun selectFilter(filter: ToolkitTilesFilter) {
        setState { copy(selectedFilter = filter) }
    }

    private fun toggleCategory(categoryId: String) {
        val expandedIds = state.value.expandedCategoryIds
        val updated = expandedIds.mutate { if (categoryId in it) it.remove(categoryId) else it.add(categoryId) }
        setState { copy(expandedCategoryIds = updated) }
        saveExpandedJob = saveExpandedJob.restart {
            launchReport(action = ToolkitTilesOperationNames.SAVE_EXPANDED_CATEGORIES) {
                toolkitTilesRepository.saveExpandedCategoryIds(updated)
            }
        }
    }

    private fun handleAddTile(requestKey: String?) {
        startOperation(action = ToolkitTilesOperationNames.ADD_TILE)
        if (requestKey == null) {
            showNoTileMessage()
        } else {
            setState { copy(pendingTileRequest = requestKey) }
        }
    }

    /**
     * Records how the request to add a tile ended and re-reads Quick Settings membership.
     *
     * The tap itself is not reported: every tap ends here with an outcome, so the outcome event
     * already counts the requests and says what became of each.
     */
    private fun handleTileRequestFinished(requestKey: String, result: TileRequestResult) {
        telemetryRepository.logQuickSettingsTileRequest(
            tileId = requestKey,
            outcome = result.toAnalyticsOutcome(),
        )
        refreshStatuses()
    }

    private fun handleTileSetup(tileId: String) {
        telemetryRepository.logSelectContent(
            contentType = "tile_setup",
            itemId = tileId,
        )
        startOperation(
            action = ToolkitTilesOperationNames.OPEN_TILE_SETUP,
            extra = mapOf(ToolkitTilesConstants.TILE_ID to tileId),
        )
        showNoTileMessage()
    }

    private fun showNoTileMessage() {
        showMessage(UiMessage(NoTileText))
    }

    private companion object {
        val LoadFailedText = UiText.StringResource(R.string.tiles_error_failed_to_load)
        val NoTileText = UiText.StringResource(R.string.tiles_no_tile_message)
    }
}
