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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.constants

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds

/**
 * Tool ordering and native ad placement constants owned by the Play workspace.
 */
internal object PlayWorkspaceConstants {
    /** The list ID Play reports its cards' exposure under, as `tool_used` names the workspace. */
    const val PLAY_WORKSPACE: String = "play"

    /** Ordered tool identifiers displayed across the Play sections. */
    val TOOL_IDS: List<String> = listOf(
        ToolkitTileIds.DECISION_WHEEL,
        ToolkitTileIds.RANDOM_NUMBER,
        ToolkitTileIds.COIN_FLIP,
        ToolkitTileIds.DICE_ROLL,
        ToolkitTileIds.BELL,
    )

    /** Placement and cache key for the Play overview native ad slot. */
    const val OVERVIEW_AD_PLACEMENT_KEY: String = "play_overview"
}
