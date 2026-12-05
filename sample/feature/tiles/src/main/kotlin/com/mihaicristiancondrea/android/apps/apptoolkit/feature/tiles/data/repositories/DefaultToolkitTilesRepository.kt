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
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitQuickTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.storageCall
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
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

    override val expandedCategoryIds: Flow<Set<String>> =
        preferencesDataSource.expandedCategoryIds.map { persistedIds ->
            persistedIds ?: catalogue
                .filter(ToolkitTileCategoryData::initiallyExpanded)
                .mapTo(mutableSetOf(), ToolkitTileCategoryData::id)
        }

    override suspend fun saveExpandedCategoryIds(categoryIds: Set<String>) {
        storageCall { preferencesDataSource.saveExpandedCategoryIds(categoryIds) }
    }

    override suspend fun currentTileCategories(): ImmutableList<ToolkitTileCategoryData> {
        val activeTiles = quickSettingsDataSource.activeTileComponents()
        return filterUnavailableTorchTools(
            categories = catalogue,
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

    private val catalogue: ImmutableList<ToolkitTileCategoryData> = persistentListOf(
        ToolkitTileCategoryData(id = "sensors", tiles = persistentListOf(
            tile(ToolkitTileIds.COMPASS), tile(ToolkitTileIds.BUBBLE_LEVEL),
        )),
        ToolkitTileCategoryData(id = "system", tiles = persistentListOf(
            tile(ToolkitTileIds.FLASH_DIMMER, requestKey = ToolkitTileIds.FLASH_DIMMER), tile(ToolkitTileIds.SOS),
        )),
        ToolkitTileCategoryData(id = "sound", tiles = persistentListOf(tile(ToolkitTileIds.WATER_EJECT))),
        ToolkitTileCategoryData(id = "wellbeing", tiles = persistentListOf(tile(ToolkitTileIds.BREATHING))),
        // The last Quick Tools section: Material Colors opens its full-height palette page.
        ToolkitTileCategoryData(id = "colors", tiles = persistentListOf(
            tile(ToolkitTileIds.MATERIAL_COLORS, quickTool = ToolkitQuickTool.MaterialColors),
        )),
        ToolkitTileCategoryData(id = "chance", tiles = persistentListOf(
            tile(ToolkitTileIds.DECISION_WHEEL), tile(ToolkitTileIds.RANDOM_NUMBER),
            tile(ToolkitTileIds.COIN_FLIP, requestKey = ToolkitTileIds.COIN_FLIP),
            tile(ToolkitTileIds.DICE_ROLL, requestKey = ToolkitTileIds.DICE_ROLL),
        )),
        ToolkitTileCategoryData(id = "toys", tiles = persistentListOf(tile(ToolkitTileIds.BELL))),
        ToolkitTileCategoryData(id = "measure", tiles = persistentListOf(
            tile(ToolkitTileIds.RULER), tile(ToolkitTileIds.PROTRACTOR), tile(ToolkitTileIds.UNIT_CONVERTER),
            tile(ToolkitTileIds.BILL_SPLITTER), tile(ToolkitTileIds.COUNTER, requestKey = ToolkitTileIds.COUNTER),
            tile(ToolkitTileIds.REACTION_TEST),
        )),
    )
}

private fun tile(
    id: String,
    status: ToolkitTileStatus = ToolkitTileStatus.Available,
    quickTool: ToolkitQuickTool? = null,
    requestKey: String? = null,
) = ToolkitTileData(id = id, status = status, quickTool = quickTool, requestKey = requestKey)

internal fun filterUnavailableTorchTools(
    categories: List<ToolkitTileCategoryData>,
    isTorchAvailable: Boolean,
): List<ToolkitTileCategoryData> {
    if (isTorchAvailable) return categories
    return categories.mapNotNull { category ->
        val visibleTiles = category.tiles.filterNot { it.id in TORCH_TOOL_IDS }.toImmutableList()
        category.copy(tiles = visibleTiles).takeIf { visibleTiles.isNotEmpty() }
    }
}

private val TORCH_TOOL_IDS = setOf(
    ToolkitTileIds.FLASH_DIMMER,
    ToolkitTileIds.MORSE,
    ToolkitTileIds.SOS,
)
