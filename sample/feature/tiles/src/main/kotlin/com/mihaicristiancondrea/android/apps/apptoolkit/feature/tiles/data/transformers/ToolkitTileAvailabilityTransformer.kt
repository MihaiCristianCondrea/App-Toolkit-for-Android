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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.transformers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import kotlinx.collections.immutable.toImmutableList

/**
 * The catalogue without the tools that need a torch when the device has none, leaving out any
 * category that has no tool left.
 */
internal fun filterUnavailableTorchTools(
    categories: List<ToolkitTileCategoryData>,
    isTorchAvailable: Boolean,
): List<ToolkitTileCategoryData> {
    if (isTorchAvailable) return categories
    return categories.mapNotNull { category ->
        val visibleTiles = category.tiles.filterNot { it.id in ToolkitTileIds.TORCH_TOOLS }.toImmutableList()
        category.copy(tiles = visibleTiles).takeIf { visibleTiles.isNotEmpty() }
    }
}
