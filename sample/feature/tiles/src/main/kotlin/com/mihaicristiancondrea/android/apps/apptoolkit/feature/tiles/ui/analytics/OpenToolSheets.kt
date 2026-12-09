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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The tools whose sheet is open, so `tool_used` can say whether a tool was used in its sheet or
 * straight on its card. The sheets register themselves while they are shown; a tool's ViewModel is
 * shared by its card and its sheet, so the sheet being open is what tells the two apart.
 */
open class OpenToolSheets(
    private val reviewReadiness: ToolReviewReadiness? = null,
) {
    private val open: MutableMap<String, Int> = mutableMapOf()
    private val mutableHasOpenSheets: MutableStateFlow<Boolean> = MutableStateFlow(value = false)

    /** Whether any tool sheet is currently open in the UI hierarchy. */
    val hasOpenSheets: StateFlow<Boolean> = mutableHasOpenSheets.asStateFlow()

    /** Whether the sheet of [toolId] is open. */
    @Synchronized
    fun isOpen(toolId: String): Boolean = (open[toolId] ?: 0) > 0

    /** The sheet of [toolId] opened. SOS and Morse share one sheet, so either opens both. */
    @Synchronized
    fun opened(toolId: String) {
        toolsOf(toolId).forEach { id -> open[id] = (open[id] ?: 0) + 1 }
        updateHasOpenSheets()
    }

    /** The sheet of [toolId] closed. */
    @Synchronized
    fun closed(toolId: String) {
        toolsOf(toolId).forEach { id ->
            val count: Int = (open[id] ?: 0) - 1
            if (count > 0) open[id] = count else open.remove(id)
        }
        updateHasOpenSheets()
    }

    private fun updateHasOpenSheets() {
        val anyOpen = open.isNotEmpty()
        mutableHasOpenSheets.value = anyOpen
        reviewReadiness?.setHasOpenSheets(hasOpenSheets = anyOpen)
    }

    private fun toolsOf(toolId: String): Set<String> = when (toolId) {
        ToolkitTileIds.SOS, ToolkitTileIds.MORSE -> setOf(ToolkitTileIds.SOS, ToolkitTileIds.MORSE)
        else -> setOf(toolId)
    }

    /** The app's one registry, shared by the sheets and every tool's usage tracker. */
    companion object : OpenToolSheets()
}
