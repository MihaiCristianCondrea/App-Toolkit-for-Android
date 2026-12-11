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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory

/**
 * The colour identity of the tool with this [ToolkitTileIds] id. The marketing kit gives each tool
 * the same accent as its `palette`. Unknown ids are gold, like every tool without its own accent.
 */
internal fun toolAccentOf(toolId: String): ToolAccent = when (toolId) {
    ToolkitTileIds.COMPASS, ToolkitTileIds.BUBBLE_LEVEL -> ToolAccent.Teal
    ToolkitTileIds.WATER_EJECT -> ToolAccent.Blue
    ToolkitTileIds.BREATHING -> ToolAccent.Orange
    ToolkitTileIds.SOS, ToolkitTileIds.MORSE -> ToolAccent.Red
    ToolkitTileIds.UNIT_CONVERTER, ToolkitTileIds.BILL_SPLITTER -> ToolAccent.Magenta
    else -> ToolAccent.Gold
}

/**
 * The colour identity shared by a section's tools. A section takes that accent when every tool in
 * [toolIds] uses the same palette, and falls back to [ToolAccent.Gold] for mixed or empty sections.
 */
internal fun sectionAccentOf(toolIds: Collection<String>): ToolAccent =
    toolIds.map { toolId -> toolAccentOf(toolId = toolId) }.distinct().singleOrNull() ?: ToolAccent.Gold

/** This tool's colour identity. */
internal val ToolkitTile.accent: ToolAccent
    get() = toolAccentOf(toolId = id)

/** This category's section header accent, derived from its tools. */
internal val ToolkitTileCategory.accent: ToolAccent
    get() = sectionAccentOf(toolIds = tiles.map { tile -> tile.id })
