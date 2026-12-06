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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.BillSplitterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.CounterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.ProtractorToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.ReactionTestToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.UnitConverterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.WidgetDetailStyle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.rememberOverviewNativeAd
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ConversionLine
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.MeasureDetail
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.MeasureFace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ReactionWidget
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.constants.AdsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolDesignTheme
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.labelResId
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import android.widget.Toast
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.transformers.workspaceTools
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.RequestQuickSettingsTileEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.contracts.CounterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.WorkspaceToolIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toWorkspaceToolkitTiles
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.states.CounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.states.BillSplitterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.states.UnitConverterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionTestToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.formatBillAmount
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolkitToolBottomSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolWorkspace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolPair
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolWidget
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.toolCorners
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.views.CounterControls
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.NUMBERS_SCREEN
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.transformers.nativeAdUnitIdForBuild
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.MessageToastHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellSearch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NumbersScreen() {
    val catalogViewModel: ToolkitTilesViewModel = koinViewModel()
    val catalogState by catalogViewModel.state.collectAsStateWithLifecycle()
    val catalogMessages by catalogViewModel.messages.collectAsStateWithLifecycle()
    LifecycleResumeEffect(catalogViewModel) {
        catalogViewModel.onEvent(ToolkitTilesEvent.Refresh)
        onPauseOrDispose { }
    }
    RequestQuickSettingsTileEffect(
        pendingRequestKey = catalogState.pendingTileRequest,
        onRequestLaunched = { catalogViewModel.onEvent(ToolkitTilesEvent.TileRequestLaunched) },
        onRequestFinished = { requestKey, result ->
            catalogViewModel.onEvent(
                ToolkitTilesEvent.TileRequestFinished(
                    requestKey = requestKey,
                    result = result,
                ),
            )
        },
    )
    MessageToastHost(
        messages = catalogMessages,
        onShown = catalogViewModel::messageShown,
        errorDuration = Toast.LENGTH_SHORT,
    )
    val catalogTools = androidx.compose.runtime.remember(catalogState.categories) {
        catalogState.workspaceTools(toolIds = WorkspaceToolIds.MEASURE)
    }
    val counter: CounterToolViewModel = koinViewModel()
    val bill: BillSplitterToolViewModel = koinViewModel()
    val converter: UnitConverterToolViewModel = koinViewModel()
    val reaction: ReactionTestToolViewModel = koinViewModel()
    val protractor: ProtractorToolViewModel = koinViewModel()
    val count by counter.state.collectAsStateWithLifecycle()
    val split by bill.state.collectAsStateWithLifecycle()
    val conversion by converter.state.collectAsStateWithLifecycle()
    val reflex by reaction.state.collectAsStateWithLifecycle()
    val angle by protractor.state.collectAsStateWithLifecycle()
    val query = LocalShellSearch.current?.query.orEmpty()
    val overviewAd = rememberOverviewNativeAd(
        placementKey = "measure_overview",
        adUnitId = nativeAdUnitIdForBuild(AdsConstants.NATIVE_AD_UNIT_ID),
        enabled = query.isBlank(),
    )
    ScreenHost(screen = NUMBERS_SCREEN) {
        NumbersScreenContent(
            count,
            contentPadding(),
            split,
            conversion,
            reflex,
            searchQuery = query,
            overviewAd = overviewAd,
            onCounter = counter::onEvent,
            protractorAngle = angle.angle,
            catalogTools = catalogTools,
            onAddTile = { requestKey -> catalogViewModel.onEvent(ToolkitTilesEvent.AddTileClicked(requestKey)) },
        )
    }
}

@Composable
internal fun NumbersScreenContent(
    counterState: CounterToolUiState, contentPadding: PaddingValues,
    bill: BillSplitterToolUiState = BillSplitterToolUiState(), converter: UnitConverterToolUiState = UnitConverterToolUiState(),
    reaction: ReactionTestToolUiState = ReactionTestToolUiState(), searchQuery: String = "",
    onCounter: (CounterToolEvent) -> Unit = {},
    protractorAngle: Float = 45f,
    catalogTools: List<ToolkitTile> = androidx.compose.runtime.remember { WorkspaceToolIds.MEASURE.toWorkspaceToolkitTiles() },
    onAddTile: (String?) -> Unit = {},
    overviewAd: (@Composable () -> Unit)? = null,
) {
    ToolDesignTheme {

        var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
        var startReaction by rememberSaveable { mutableStateOf(false) }
        val resources = LocalResources.current
        val locale = LocalConfiguration.current.locales[0]
        val query = searchQuery.trim()
        val tools = androidx.compose.runtime.remember(catalogTools, query, resources) {
            if (query.isBlank()) catalogTools
            else catalogTools.filter {
                resources.getString(it.titleResId).contains(query, true) ||
                    resources.getString(it.summaryResId).contains(query, true)
            }
        }
        val sections = androidx.compose.runtime.remember {
            listOf(
                Triple(R.string.section_length, ToolSymbols.Rounded.SquareFoot, listOf(ToolkitTileIds.RULER, ToolkitTileIds.PROTRACTOR)),
                Triple(R.string.section_convert, ToolSymbols.Rounded.SwapHoriz, listOf(ToolkitTileIds.UNIT_CONVERTER, ToolkitTileIds.BILL_SPLITTER)),
                Triple(R.string.section_count, ToolSymbols.Rounded.Timer, listOf(ToolkitTileIds.COUNTER, ToolkitTileIds.REACTION_TEST)),
            )
        }
        ToolWorkspace(contentPadding) {
            if (tools.isEmpty()) Text(stringResource(R.string.tiles_filter_empty))
            sections.forEach { (title, icon, ids) ->
                val visible = tools.filter { it.id in ids }
                if (visible.isNotEmpty()) ToolSection(stringResource(title), icon, Modifier) {
                    if (title == R.string.section_count) Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                        visible.forEachIndexed { index, tile ->
                            val shape = toolCorners(0, 1, top = index == 0, bottom = index == visible.lastIndex)
                            if (tile.id == ToolkitTileIds.COUNTER) {
                                ToolWidget(tile, { selectedId = tile.id; startReaction = false }, Modifier.fillMaxWidth(), shape,
                                    headerAction = {
                                        TextButton(onClick = { onCounter(CounterToolEvent.Reset) }, enabled = counterState.count > 0) {
                                            Icon(ToolSymbols.Refresh, null, Modifier.size(ButtonDefaults.IconSize))
                                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                            Text(stringResource(R.string.tool_counter_reset))
                                        }
                                    },
                                    padding = PaddingValues(
                                        start = MaterialTheme.spacing.large,
                                        end = MaterialTheme.spacing.large,
                                        top = MaterialTheme.spacing.medium,
                                        bottom = MaterialTheme.spacing.large,
                                    ),
                                    spacing = MaterialTheme.spacing.small) {
                                    CounterControls(counterState.count,
                                        onIncrement = { onCounter(CounterToolEvent.Increment) },
                                        onDecrement = { onCounter(CounterToolEvent.Decrement) })
                                }
                            } else ReactionWidget(tile, reaction.bestTimeMs, shape,
                                onOpen = { selectedId = tile.id; startReaction = false },
                                onStart = { startReaction = true; selectedId = tile.id })
                        }
                    } else ToolPair(visible) { tile, shape ->
                        ToolWidget(tile, { selectedId = tile.id }, Modifier.weight(1f).fillMaxHeight(), shape,
                            when (tile.id) {
                                ToolkitTileIds.UNIT_CONVERTER -> MaterialTheme.colorScheme.secondaryContainer
                                ToolkitTileIds.BILL_SPLITTER -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }) {
                            when (tile.id) {
                                ToolkitTileIds.RULER -> {
                                    MeasureFace(protractor = false)
                                    MeasureDetail("mm / in", stringResource(R.string.widget_ruler_note))
                                }
                                ToolkitTileIds.PROTRACTOR -> {
                                    MeasureFace(protractor = true, angle = protractorAngle)
                                    MeasureDetail(stringResource(R.string.tile_service_azimuth_format, protractorAngle.roundToInt()), stringResource(R.string.widget_protractor_note))
                                }
                                ToolkitTileIds.UNIT_CONVERTER -> {
                                    Column(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmallIncreased)) {
                                        ConversionLine(converter.left, converter.from.symbol)
                                        Icon(ToolSymbols.SwapVert, null, Modifier.size(20.dp))
                                        ConversionLine(converter.right, converter.to.symbol)
                                    }
                                    Text(stringResource(converter.category.labelResId()), style = WidgetDetailStyle)
                                }
                                ToolkitTileIds.BILL_SPLITTER -> {
                                    Icon(ToolSymbols.Rounded.Group, null, Modifier.padding(bottom = MaterialTheme.spacing.extraSmall).size(40.dp))
                                    Text(bill.result?.let { formatBillAmount(it.perPerson, bill.currency, locale) } ?: "—",
                                        style = MaterialTheme.typography.headlineLarge.copy(lineHeight = 38.sp), fontWeight = FontWeight.Medium, maxLines = 1)
                                    Text(stringResource(R.string.tool_bill_per_person).lowercase(locale), style = WidgetDetailStyle)
                                    Text(
                                        text = (if (bill.tipEnabled) stringResource(R.string.tool_tip_percent, bill.tipPercent) + " " + stringResource(R.string.tool_bill_tip).lowercase(locale) else stringResource(R.string.no_tip)) +
                                            " · " + (bill.people.toIntOrNull() ?: 1).let { pluralStringResource(R.plurals.widget_people, it, it) },
                                        style = WidgetDetailStyle,
                                    )
                                }
                            }
                        }
                    }
                }
                if (query.isBlank() && title == R.string.section_convert && visible.isNotEmpty()) {
                    overviewAd?.invoke()
                }
            }
        }
        catalogTools.firstOrNull { it.id == selectedId }?.let { tile ->
            ToolkitToolBottomSheet(
                tile = tile,
                onClose = { selectedId = null; startReaction = false },
                startReaction = startReaction,
                onAddTile = { onAddTile(tile.requestKey) },
                onSetupTile = {},
            )
        }
    }
}
