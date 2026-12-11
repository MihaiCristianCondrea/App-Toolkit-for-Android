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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesFilter
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * Filters [ToolkitTileCategory] entries to match [filter], keeping all categories when no category
 * identifier is selected.
 */
internal fun ImmutableList<ToolkitTileCategory>.filterFor(
    filter: ToolkitTilesFilter,
): List<ToolkitTileCategory> {
    val categoryId = filter.categoryId ?: return this
    return filter { category -> category.id == categoryId }
}

/**
 * Narrows the catalog to what [query] names: a category whose title matches keeps all its tiles,
 * and any other keeps only the tiles whose title or summary match. [text] resolves a string
 * resource.
 */
internal fun List<ToolkitTileCategory>.search(
    query: String,
    text: (Int) -> String,
): List<ToolkitTileCategory> {
    val needle = query.trim()
    if (needle.isEmpty()) return this
    return mapNotNull { category ->
        if (text(category.titleResId).contains(needle, ignoreCase = true)) return@mapNotNull category
        val tiles = category.tiles.search(query = needle, text = text)
        if (tiles.isEmpty()) null else category.copy(tiles = tiles.toImmutableList())
    }
}

/**
 * Filters a flat workspace tool list to entries whose localized title or summary matches [query].
 * [text] resolves a string resource.
 */
@JvmName("searchTiles")
internal fun List<ToolkitTile>.search(
    query: String,
    text: (Int) -> String,
): List<ToolkitTile> {
    val needle = query.trim()
    if (needle.isEmpty()) return this
    return filter { tile ->
        text(tile.titleResId).contains(needle, ignoreCase = true) ||
            text(tile.summaryResId).contains(needle, ignoreCase = true) ||
            (tile.id == ToolkitTileIds.SOS && (
                text(R.string.tile_morse_title).contains(needle, ignoreCase = true) ||
                    text(R.string.tile_morse_summary).contains(needle, ignoreCase = true)
                ))
    }
}

/**
 * Finds distinct tools in the available [ToolkitTileCategory] entries using localized [text].
 * A Morse alias resolves to the shared SOS tool when that entry is available.
 */
internal fun List<ToolkitTileCategory>.searchTools(
    query: String,
    text: (Int) -> String,
): List<ToolkitTile> {
    val hasSharedSignalTool = any { category -> category.tiles.any { it.id == ToolkitTileIds.SOS } }
    return search(query = query, text = text)
        .flatMap { category -> category.tiles }
        .filterNot { tile -> hasSharedSignalTool && tile.id == ToolkitTileIds.MORSE }
        .distinctBy { tile -> tile.id }
}
