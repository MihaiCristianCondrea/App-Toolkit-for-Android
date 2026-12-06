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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.ToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings.QuickSettingsTilesLocalDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileCatalogue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.transformers.filterUnavailableTorchTools
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.asStorageFlow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.storageCall
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

class DefaultToolkitTilesRepository(
    private val torchRepository: TorchRepository,
    private val preferencesDataSource: ToolkitTilesPreferencesDataSource,
    private val quickSettingsDataSource: QuickSettingsTilesLocalDataSource,
) : ToolkitTilesRepository {

    private val refreshRequests = MutableSharedFlow<Unit>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override fun tileCategories(): Flow<ImmutableList<ToolkitTileCategoryData>> =
        refreshRequests
            .onStart { emit(Unit) }
            .map { currentTileCategories() }

    override fun refreshTileCategories() {
        refreshRequests.tryEmit(Unit)
    }

    override fun recordTileMembership(componentName: String, added: Boolean) {
        quickSettingsDataSource.recordTileAdded(componentName, added)
        refreshTileCategories()
    }

    override suspend fun requestAddTile(requestKey: String): TileRequestResult {
        val result = quickSettingsDataSource.requestAddTile(requestKey)
        when (result) {
            is TileRequestResult.Added -> recordTileMembership(result.componentName, added = true)
            is TileRequestResult.AlreadyAdded ->
                recordTileMembership(result.componentName, added = true)

            TileRequestResult.Declined,
            TileRequestResult.Failed,
            TileRequestResult.Unsupported,
            TileRequestResult.Unavailable -> Unit
        }
        return result
    }

    override val expandedCategoryIds: Flow<Set<String>> =
        preferencesDataSource.expandedCategoryIds
            .asStorageFlow()
            .map { persistedIds ->
                persistedIds ?: ToolkitTileCatalogue.CATEGORIES
                    .filter(ToolkitTileCategoryData::initiallyExpanded)
                    .mapTo(mutableSetOf(), ToolkitTileCategoryData::id)
            }

    override suspend fun saveExpandedCategoryIds(categoryIds: Set<String>) {
        storageCall { preferencesDataSource.saveExpandedCategoryIds(categoryIds) }
    }

    override suspend fun currentTileCategories(): ImmutableList<ToolkitTileCategoryData> {
        val activeTiles = quickSettingsDataSource.activeTileComponents()
        return filterUnavailableTorchTools(
            categories = ToolkitTileCatalogue.CATEGORIES,
            isTorchAvailable = torchRepository.state.value.capabilities.isAvailable,
        ).map { category ->
            category.copy(
                tiles = category.tiles.map { tile ->
                    val componentName = tile.requestKey?.let(quickSettingsDataSource::componentName)
                    if (componentName != null && componentName in activeTiles) {
                        tile.copy(status = ToolkitTileStatus.Added)
                    } else if (componentName != null && quickSettingsDataSource.supportsAddTileRequest) {
                        tile.copy(status = ToolkitTileStatus.NotAdded)
                    } else tile
                }.toImmutableList(),
            )
        }.toImmutableList()
    }
}
