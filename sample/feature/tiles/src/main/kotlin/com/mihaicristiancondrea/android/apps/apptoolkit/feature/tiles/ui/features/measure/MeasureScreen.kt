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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import androidx.compose.runtime.CompositionLocalProvider
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.rememberToolExposure

import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.DigitCount
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.ToolkitTilesViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.RequestQuickSettingsTileEffect
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.BillSplitterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.billsplitter.states.BillSplitterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.CounterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.contracts.CounterToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.counter.states.CounterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.DigitCounterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.constants.MeasureWorkspaceConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.views.MeasureSectionWidgets
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.protractor.ProtractorToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.ReactionTestToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionTestToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.UnitConverterToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.unitconverter.states.UnitConverterToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.sectionAccentOf
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toWorkspaceToolkitTiles
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolDesignTheme
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.transformers.workspaceTools
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolkitToolBottomSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.rememberOverviewNativeAd
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolWorkspace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.search.ToolWorkspaceSearch
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.constants.AdsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.transformers.nativeAdUnitIdForBuild
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.MessageToastHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellSearch
import kotlinx.collections.immutable.ImmutableList
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful Measure workspace screen. Connects the shared [ToolkitTilesViewModel] and individual
 * Measure tool ViewModels, manages Quick Settings tile requests and overview native ad loading,
 * and reports screen tracking under [AppScreenTracking.Screens.MEASURE].
 */
@Composable
fun MeasureScreen(onAddPaintChipsWidget: (() -> Boolean)? = null) {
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
    val catalogTools = remember(catalogState.categories) {
        catalogState.workspaceTools(toolIds = MeasureWorkspaceConstants.TOOL_IDS)
    }
    val counter: CounterToolViewModel = koinViewModel()
    val bill: BillSplitterToolViewModel = koinViewModel()
    val converter: UnitConverterToolViewModel = koinViewModel()
    val digitCounter: DigitCounterToolViewModel = koinViewModel()
    val reaction: ReactionTestToolViewModel = koinViewModel()
    val protractor: ProtractorToolViewModel = koinViewModel()
    val count by counter.state.collectAsStateWithLifecycle()
    val split by bill.state.collectAsStateWithLifecycle()
    val conversion by converter.state.collectAsStateWithLifecycle()
    val digitCount by digitCounter.state.collectAsStateWithLifecycle()
    val reflex by reaction.state.collectAsStateWithLifecycle()
    val angle by protractor.state.collectAsStateWithLifecycle()
    val query = LocalShellSearch.current?.query.orEmpty()
    val overviewAd = rememberOverviewNativeAd(
        placementKey = MeasureWorkspaceConstants.OVERVIEW_AD_PLACEMENT_KEY,
        adUnitId = nativeAdUnitIdForBuild(releaseId = AdsConstants.NATIVE_AD_UNIT_ID),
        enabled = query.isBlank(),
    )
    ScreenHost(screen = AppScreenTracking.Screens.MEASURE) {
        MeasureScreenContent(
            counterState = count,
            contentPadding = contentPadding(),
            bill = split,
            converter = conversion,
            digits = digitCount.digits,
            reaction = reflex,
            searchQuery = query,
            onCounter = counter::onEvent,
            protractorAngle = angle.angle,
            catalogTools = catalogTools,
            searchCatalogue = catalogState.categories,
            onCatalogueEvent = catalogViewModel::onEvent,
            onAddPaintChipsWidget = onAddPaintChipsWidget,
            overviewAd = overviewAd,
        )
    }
}

/**
 * Stateless Measure workspace content rendering length, conversion, and counting tool sections,
 * the optional native ad slot between conversion and counting, and the selected tool sheet.
 */
@Composable
internal fun MeasureScreenContent(
    counterState: CounterToolUiState,
    contentPadding: PaddingValues,
    bill: BillSplitterToolUiState = BillSplitterToolUiState(),
    converter: UnitConverterToolUiState = UnitConverterToolUiState(),
    digits: DigitCount = DigitCount(),
    reaction: ReactionTestToolUiState = ReactionTestToolUiState(),
    searchQuery: String = "",
    onCounter: (CounterToolEvent) -> Unit = {},
    protractorAngle: Float = 45f,
    catalogTools: List<ToolkitTile> = remember {
        MeasureWorkspaceConstants.TOOL_IDS.toWorkspaceToolkitTiles()
    },
    searchCatalogue: Loadable<ImmutableList<ToolkitTileCategory>> = Loadable.Loading,
    onCatalogueEvent: (ToolkitTilesEvent) -> Unit = {},
    onAddPaintChipsWidget: (() -> Boolean)? = null,
    overviewAd: (@Composable () -> Unit)? = null,
) {
    ToolDesignTheme {
        var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
        var startReaction by rememberSaveable { mutableStateOf(false) }
        val locale = LocalConfiguration.current.locales[0]
        val tools = catalogTools

        val exposure: ToolExposure = rememberToolExposure(
            workspace = MeasureWorkspaceConstants.MEASURE_WORKSPACE,
            toolOrder = MeasureWorkspaceConstants.TOOL_IDS,
        )
        ToolWorkspaceSearch(
            query = searchQuery,
            catalogue = searchCatalogue,
            workspace = MeasureWorkspaceConstants.MEASURE_WORKSPACE,
            workspaceTools = MeasureWorkspaceConstants.TOOL_IDS,
            padding = contentPadding,
            onEvent = onCatalogueEvent,
            onAddPaintChipsWidget = onAddPaintChipsWidget,
        ) {
            CompositionLocalProvider(LocalToolExposure provides exposure) {
                ToolWorkspace(
                    padding = contentPadding,
                    modifier = Modifier.testTag("workspace_measure"),
                ) {
                    if (tools.isEmpty()) Text(text = stringResource(id = R.string.tiles_filter_empty))
                    MeasureWorkspaceConstants.SECTIONS.forEach { section ->
                        val visible = tools.filter { it.id in section.toolIds }
                        if (visible.isNotEmpty()) {
                            ToolSection(
                                title = stringResource(id = section.titleResId),
                                icon = section.icon,
                                modifier = Modifier,
                                accent = sectionAccentOf(toolIds = section.toolIds),
                            ) {
                                MeasureSectionWidgets(
                                    section = section,
                                    visibleTools = visible,
                                    counterState = counterState,
                                    bill = bill,
                                    converter = converter,
                                    digits = digits,
                                    reaction = reaction,
                                    protractorAngle = protractorAngle,
                                    locale = locale,
                                    onCounter = onCounter,
                                    onOpenTool = { tileId ->
                                        selectedId = tileId
                                        startReaction = false
                                    },
                                    onStartReaction = { tileId ->
                                        startReaction = true
                                        selectedId = tileId
                                    },
                                )
                            }
                            if (section.showsOverviewAdAfter) {
                                overviewAd?.invoke()
                            }
                        }
                    }
                }
            }
        }

        catalogTools.firstOrNull { it.id == selectedId }?.let { tile ->
            ToolkitToolBottomSheet(
                tile = tile,
                onClose = {
                    selectedId = null
                    startReaction = false
                },
                startReaction = startReaction,
                onAddTile = { onCatalogueEvent(ToolkitTilesEvent.AddTileClicked(requestKey = tile.requestKey)) },
                onSetupTile = { onCatalogueEvent(ToolkitTilesEvent.TileSetupClicked(tileId = tile.id)) },
            )
        }
    }
}
