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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.views


import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.DigitCount
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.states.BillSplitterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.contracts.CounterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.states.CounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.models.MeasureSectionDefinition
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionTestToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.states.UnitConverterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import java.util.Locale

/**
 * Renders the overview cards for a single Measure [section] using either stacked full-width count
 * widgets or a two-column pair of measurement and conversion cards.
 */
@Composable
internal fun MeasureSectionWidgets(
    section: MeasureSectionDefinition,
    visibleTools: List<ToolkitTile>,
    counterState: CounterToolUiState,
    bill: BillSplitterToolUiState,
    converter: UnitConverterToolUiState,
    digits: DigitCount,
    reaction: ReactionTestToolUiState,
    protractorAngle: Float,
    locale: Locale,
    onCounter: (CounterToolEvent) -> Unit,
    onOpenTool: (String) -> Unit,
    onStartReaction: (String) -> Unit,
) {
    if (section.isStackedCountSection) {
        MeasureCountSectionWidgets(
            visibleTools = visibleTools,
            counterState = counterState,
            digits = digits,
            reaction = reaction,
            onCounter = onCounter,
            onOpenTool = onOpenTool,
            onStartReaction = onStartReaction,
        )
    } else {
        MeasurePairedSectionWidgets(
            visibleTools = visibleTools,
            bill = bill,
            converter = converter,
            protractorAngle = protractorAngle,
            locale = locale,
            onOpenTool = onOpenTool,
        )
    }
}
