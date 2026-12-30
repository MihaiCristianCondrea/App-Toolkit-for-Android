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
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue

/** Only catalogue identifiers may enter product analytics, never tool inputs or results. */
internal fun toolWorkspace(toolId: String): String = when (toolId) {
    ToolkitTileIds.COIN_FLIP, ToolkitTileIds.DICE_ROLL,
    ToolkitTileIds.RANDOM_NUMBER, ToolkitTileIds.DECISION_WHEEL, ToolkitTileIds.BELL -> "play"
    ToolkitTileIds.RULER, ToolkitTileIds.PROTRACTOR, ToolkitTileIds.UNIT_CONVERTER,
    ToolkitTileIds.BILL_SPLITTER, ToolkitTileIds.COUNTER, ToolkitTileIds.DIGIT_COUNTER,
    ToolkitTileIds.REACTION_TEST -> "measure"
    ToolkitTileIds.COMPASS, ToolkitTileIds.BUBBLE_LEVEL, ToolkitTileIds.FLASH_DIMMER,
    ToolkitTileIds.MORSE, ToolkitTileIds.SOS, ToolkitTileIds.WATER_EJECT,
    ToolkitTileIds.BREATHING, ToolkitTileIds.MATERIAL_COLORS -> "quick_tools"
    else -> error("Unknown catalogue tool")
}

/** Records [toolId] opening from [source] in the workspace where the user tapped. */
internal fun toolOpenedEvent(
    toolId: String,
    source: String,
    workspace: String = toolWorkspace(toolId = toolId),
): AnalyticsEvent {
    require(source in ToolGa4Contract.ToolOpenSource.all)
    require(workspace == "quick_tools" || workspace == "measure" || workspace == "play")
    return AnalyticsEvent(
        name = ToolGa4Contract.EventName.TOOL_OPENED,
        params = toolJourneyParams(toolId) + mapOf(
            ToolGa4Contract.Param.SOURCE to AnalyticsValue.Str(source),
            ToolGa4Contract.Param.WORKSPACE to AnalyticsValue.Str(workspace),
        ),
    )
}

/**
 * [toolId] as an item of its workspace's list, for the exposure of its card: GA4's item ID and name
 * are the tool ID, its category the workspace and its second category the section it sits in.
 */
internal fun toolItem(toolId: String, sectionId: String?, index: Int?): AnalyticsItem = AnalyticsItem(
    itemId = toolId,
    itemCategory = toolWorkspace(toolId),
    itemCategory2 = sectionId,
    index = index,
)

internal fun toolCycleFinishedEvent(toolId: String, outcome: String): AnalyticsEvent {
    require(outcome in ToolGa4Contract.ToolCycleOutcome.all)
    return AnalyticsEvent(
        name = ToolGa4Contract.EventName.TOOL_CYCLE_FINISHED,
        params = toolJourneyParams(toolId) + (ToolGa4Contract.Param.OUTCOME to AnalyticsValue.Str(outcome)),
    )
}

internal fun toolJourneyParams(toolId: String): Map<String, AnalyticsValue> = mapOf(
    ToolGa4Contract.Param.TOOL_ID to AnalyticsValue.Str(toolId),
    ToolGa4Contract.Param.WORKSPACE to AnalyticsValue.Str(toolWorkspace(toolId)),
)
