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

internal object ToolGa4Contract {
    object EventName {
        const val TOOL_OPENED = "tool_opened"
        const val TOOL_USED = "tool_used"
        const val TOOL_CYCLE_FINISHED = "tool_cycle_finished"
        const val QUICK_SETTINGS_TILE_REQUEST = "quick_settings_tile_request"
        const val POST_SCORE = "post_score"
    }
    object Param {
        const val TOOL_ID = "tool_id"
        const val WORKSPACE = "workspace"
        const val OUTCOME = "outcome"
        const val TILE_ID = "tile_id"
        const val SOURCE = "source"
        const val SURFACE = "surface"
        const val SCORE = "score"
        const val CHARACTER = "character"
    }
    object ToolCycleOutcome {
        const val COMPLETED = "completed"
        const val CANCELLED = "cancelled"
        const val FAILED = "failed"
        val all = setOf(COMPLETED, CANCELLED, FAILED)
    }
    /** Where a tool sheet was opened from: the `source` of `tool_opened`. */
    object ToolOpenSource {
        /** A card on a workspace overview. */
        const val CARD = "card"

        /** A card the tab search showed. */
        const val SEARCH = "search"

        /** A chip of the Paint Chips home screen widget, which opens the Material Colors tool. */
        const val WIDGET = "widget"
        val all = setOf(CARD, SEARCH, WIDGET)
    }

    /** Where a tool was used: the `surface` of `tool_used`. */
    object ToolUseSurface {
        /** Straight on its card, such as flipping the coin on the Play overview. */
        const val CARD = "card"

        /** In its sheet or full-screen tool. */
        const val SHEET = "sheet"
        val all = setOf(CARD, SHEET)
    }

    /** User properties the tiles feature sets; a user-scoped custom dimension each. */
    object UserProperty {
        /** How many of the app's Quick Settings tiles are in the panel: `0` to the number of tiles. */
        const val QS_TILES_ADDED = "qs_tiles_added"
    }

    object TileRequestOutcome {
        const val ADDED = "added"
        const val ALREADY_ADDED = "already_added"
        const val DECLINED = "declined"
        const val FAILED = "failed"
        const val UNSUPPORTED = "unsupported"
        const val UNAVAILABLE = "unavailable"
        val all = setOf(ADDED, ALREADY_ADDED, DECLINED, FAILED, UNSUPPORTED, UNAVAILABLE)
    }
    val requiredParamsByEvent = mapOf(
        EventName.TOOL_OPENED to setOf(Param.TOOL_ID, Param.WORKSPACE, Param.SOURCE),
        EventName.TOOL_USED to setOf(Param.TOOL_ID, Param.WORKSPACE, Param.SURFACE),
        EventName.TOOL_CYCLE_FINISHED to setOf(Param.TOOL_ID, Param.WORKSPACE, Param.OUTCOME),
        EventName.QUICK_SETTINGS_TILE_REQUEST to setOf(Param.TILE_ID, Param.OUTCOME),
        EventName.POST_SCORE to setOf(Param.SCORE, Param.CHARACTER),
    )
    fun requiredParams(eventName: String): Set<String> = requiredParamsByEvent[eventName].orEmpty()
}
