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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ToolSearchConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory

/**
 * What to open instead of a [query] that finds nothing: the tools whose name it misspells, then the
 * open tab's [workspaceTools] in their order. [text] resolves a string resource.
 */
internal fun List<ToolkitTileCategory>.suggestTools(
    query: String,
    workspaceTools: List<String>,
    text: (Int) -> String,
): List<ToolkitTile> {
    val tools = searchTools(query = "", text = text)
    val misspelt = tools.filter { tool -> text(tool.titleResId).isMisspeltAs(query.trim()) }
    val own = workspaceTools.mapNotNull { id -> tools.firstOrNull { tool -> tool.id == id } }
    return (misspelt + own).distinctBy { tool -> tool.id }.take(ToolSearchConstants.SUGGESTION_COUNT)
}

private fun String.isMisspeltAs(query: String): Boolean {
    val slips = if (query.length > ToolSearchConstants.SHORT_QUERY_LENGTH) {
        ToolSearchConstants.LONG_QUERY_SLIPS
    } else {
        ToolSearchConstants.SHORT_QUERY_SLIPS
    }
    return split(ToolSearchConstants.WORD_SEPARATORS).any { word ->
        word.length >= ToolSearchConstants.SHORTEST_WORD_LENGTH &&
            editDistance(from = query.lowercase(), to = word.lowercase()) <= slips
    }
}

/** How many letters to change, add or remove to turn [from] into [to]. */
private fun editDistance(from: String, to: String): Int {
    var row = IntArray(to.length + 1) { it }
    from.forEachIndexed { index, letter ->
        val next = IntArray(row.size)
        next[0] = index + 1
        to.forEachIndexed { column, other ->
            val changed = row[column] + if (letter == other) 0 else 1
            next[column + 1] = minOf(next[column] + 1, row[column + 1] + 1, changed)
        }
        row = next
    }
    return row.last()
}
