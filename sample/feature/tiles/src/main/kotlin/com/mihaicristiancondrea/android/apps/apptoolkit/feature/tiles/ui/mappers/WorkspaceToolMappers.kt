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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.WorkspaceToolIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * Maps a workspace tool identifier to its default available [ToolkitTile] UI model.
 */
internal fun String.toWorkspaceToolkitTile(): ToolkitTile = ToolkitTileData(
    id = this,
    status = ToolkitTileStatus.Available,
    requestKey = takeIf { it in WorkspaceToolIds.QUICK_SETTINGS_REQUEST_IDS },
).toToolkitTile()

/**
 * Maps ordered workspace tool identifiers to their default [ToolkitTile] UI models.
 */
internal fun List<String>.toWorkspaceToolkitTiles(): ImmutableList<ToolkitTile> =
    map(String::toWorkspaceToolkitTile).toImmutableList()
