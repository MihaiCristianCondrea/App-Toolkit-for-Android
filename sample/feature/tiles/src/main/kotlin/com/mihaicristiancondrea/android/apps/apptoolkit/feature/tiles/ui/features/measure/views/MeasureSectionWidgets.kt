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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.trackToolExposure

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.states.BillSplitterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.contracts.CounterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.states.CounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.views.CounterControls
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.models.MeasureSectionDefinition
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.styles.MeasureWidgetDetailStyle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionTestToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.states.UnitConverterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.formatBillAmount
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.labelResId
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.toolCorners
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolPair
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import java.util.Locale
import kotlin.math.roundToInt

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

@Composable
private fun MeasureCountSectionWidgets(
    visibleTools: List<ToolkitTile>,
    counterState: CounterToolUiState,
    reaction: ReactionTestToolUiState,
    onCounter: (CounterToolEvent) -> Unit,
    onOpenTool: (String) -> Unit,
    onStartReaction: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall)) {
        visibleTools.forEachIndexed { index, tile ->
            val shape = toolCorners(
                index = 0,
                size = 1,
                top = index == 0,
                bottom = index == visibleTools.lastIndex,
            )
            if (tile.id == ToolkitTileIds.COUNTER) {
                val colors = ToolCardDefaults.colors(accent = tile.accent)
                MeasureWidget(
                    tile = tile,
                    onOpen = { onOpenTool(tile.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .trackToolExposure(exposure = LocalToolExposure.current, toolId = tile.id),
                    shape = shape,
                    colors = colors,
                    headerAction = {
                        TextButton(
                            onClick = { onCounter(CounterToolEvent.Reset) },
                            enabled = counterState.count > 0,
                        ) {
                            Icon(
                                imageVector = ToolSymbols.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(size = ButtonDefaults.IconSize),
                            )
                            Spacer(modifier = Modifier.width(width = ButtonDefaults.IconSpacing))
                            Text(text = stringResource(id = R.string.tool_counter_reset))
                        }
                    },
                    padding = PaddingValues(
                        start = MaterialTheme.spacing.large,
                        end = MaterialTheme.spacing.large,
                        top = MaterialTheme.spacing.medium,
                        bottom = MaterialTheme.spacing.large,
                    ),
                    spacing = MaterialTheme.spacing.small,
                ) {
                    CounterControls(
                        count = counterState.count,
                        colors = colors,
                        onIncrement = { onCounter(CounterToolEvent.Increment) },
                        onDecrement = { onCounter(CounterToolEvent.Decrement) },
                    )
                }
            } else {
                ReactionWidget(
                    tile = tile,
                    bestMs = reaction.bestTimeMs,
                    shape = shape,
                    onOpen = { onOpenTool(tile.id) },
                    onStart = { onStartReaction(tile.id) },
                    modifier = Modifier.trackToolExposure(exposure = LocalToolExposure.current, toolId = tile.id),
                )
            }
        }
    }
}

@Composable
private fun MeasurePairedSectionWidgets(
    visibleTools: List<ToolkitTile>,
    bill: BillSplitterToolUiState,
    converter: UnitConverterToolUiState,
    protractorAngle: Float,
    locale: Locale,
    onOpenTool: (String) -> Unit,
) {
    ToolPair(tools = visibleTools) { tile, shape ->
        val colors = ToolCardDefaults.colors(accent = tile.accent)
        MeasureWidget(
            tile = tile,
            onOpen = { onOpenTool(tile.id) },
            modifier = Modifier
                .weight(weight = 1f)
                .fillMaxHeight()
                .trackToolExposure(exposure = LocalToolExposure.current, toolId = tile.id),
            shape = shape,
            colors = colors,
        ) {
            when (tile.id) {
                ToolkitTileIds.RULER -> {
                    MeasureFace(protractor = false, color = colors.accent)
                    MeasureDetail(
                        value = "mm / in",
                        note = stringResource(id = R.string.widget_ruler_note),
                        colors = colors,
                    )
                }

                ToolkitTileIds.PROTRACTOR -> {
                    MeasureFace(protractor = true, color = colors.accent, angle = protractorAngle)
                    MeasureDetail(
                        value = stringResource(
                            id = R.string.tile_service_azimuth_format,
                            protractorAngle.roundToInt(),
                        ),
                        note = stringResource(id = R.string.widget_protractor_note),
                        colors = colors,
                    )
                }

                ToolkitTileIds.UNIT_CONVERTER -> {
                    Column(
                        modifier = Modifier.weight(weight = 1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(
                            space = MaterialTheme.spacing.extraSmallIncreased,
                        ),
                    ) {
                        ConversionLine(value = converter.left, unit = converter.from.symbol)
                        Icon(
                            imageVector = ToolSymbols.SwapVert,
                            contentDescription = null,
                            modifier = Modifier.size(size = 20.dp),
                        )
                        ConversionLine(value = converter.right, unit = converter.to.symbol)
                    }
                    Text(
                        text = stringResource(id = converter.category.labelResId()),
                        style = MeasureWidgetDetailStyle,
                    )
                }

                ToolkitTileIds.BILL_SPLITTER -> {
                    Icon(
                        imageVector = ToolSymbols.Rounded.Group,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(bottom = MaterialTheme.spacing.extraSmall)
                            .size(size = 40.dp),
                    )
                    Text(
                        text = bill.result?.let {
                            formatBillAmount(
                                amount = it.perPerson,
                                currency = bill.currency,
                                locale = locale,
                            )
                        } ?: "—",
                        style = MaterialTheme.typography.headlineLarge.copy(lineHeight = 38.sp),
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(id = R.string.tool_bill_per_person).lowercase(locale),
                        style = MeasureWidgetDetailStyle,
                    )
                    val tipSummary = if (bill.tipEnabled) {
                        stringResource(id = R.string.tool_tip_percent, bill.tipPercent) +
                            " " +
                            stringResource(id = R.string.tool_bill_tip).lowercase(locale)
                    } else {
                        stringResource(id = R.string.no_tip)
                    }
                    val peopleCount = bill.people.toIntOrNull() ?: 1
                    val peopleSummary = pluralStringResource(
                        id = R.plurals.widget_people,
                        count = peopleCount,
                        peopleCount,
                    )
                    Text(
                        text = "$tipSummary · $peopleSummary",
                        style = MeasureWidgetDetailStyle,
                    )
                }
            }
        }
    }
}
