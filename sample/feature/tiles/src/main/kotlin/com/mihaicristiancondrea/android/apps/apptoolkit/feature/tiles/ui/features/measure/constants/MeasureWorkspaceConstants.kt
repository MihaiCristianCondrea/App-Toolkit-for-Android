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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.constants

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.models.MeasureSectionDefinition
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols

/**
 * Tool ordering, section definitions, and native ad placement constants owned by the Measure
 * workspace.
 */
internal object MeasureWorkspaceConstants {
    /** The list ID Measure reports its cards' exposure under, as `tool_used` names the workspace. */
    const val MEASURE_WORKSPACE: String = "measure"

    /** Ordered tool identifiers displayed across the Measure sections. */
    val TOOL_IDS: List<String> = listOf(
        ToolkitTileIds.RULER,
        ToolkitTileIds.PROTRACTOR,
        ToolkitTileIds.UNIT_CONVERTER,
        ToolkitTileIds.BILL_SPLITTER,
        ToolkitTileIds.COUNTER,
        ToolkitTileIds.DIGIT_COUNTER,
        ToolkitTileIds.REACTION_TEST,
    )

    /** Placement and cache key for the Measure overview native ad slot. */
    const val OVERVIEW_AD_PLACEMENT_KEY: String = "measure_overview"

    /** Ordered section definitions rendered in the Measure workspace. */
    val SECTIONS: List<MeasureSectionDefinition> = listOf(
        MeasureSectionDefinition(
            titleResId = R.string.section_length,
            icon = ToolSymbols.Rounded.SquareFoot,
            toolIds = listOf(ToolkitTileIds.RULER, ToolkitTileIds.PROTRACTOR),
        ),
        MeasureSectionDefinition(
            titleResId = R.string.section_convert,
            icon = ToolSymbols.Rounded.SwapHoriz,
            toolIds = listOf(ToolkitTileIds.UNIT_CONVERTER, ToolkitTileIds.BILL_SPLITTER),
            showsOverviewAdAfter = true,
        ),
        MeasureSectionDefinition(
            titleResId = R.string.section_count,
            icon = ToolSymbols.Rounded.Timer,
            toolIds = listOf(ToolkitTileIds.COUNTER, ToolkitTileIds.DIGIT_COUNTER, ToolkitTileIds.REACTION_TEST),
            isStackedCountSection = true,
        ),
    )
}
