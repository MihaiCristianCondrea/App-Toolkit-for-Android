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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play

import androidx.compose.runtime.CompositionLocalProvider
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.rememberToolExposure

import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.ToolkitTilesViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.PLAY_SCREEN
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.RequestQuickSettingsTileEffect
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.CoinFlipToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.contracts.CoinFlipToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.states.CoinFlipToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.DiceRollToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.contracts.DiceRollToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.states.DiceRollToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.constants.PlayWorkspaceConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.views.PlayBellCard
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.views.PlayChanceSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.RandomNumberToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.states.RandomNumberToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.WheelToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.states.WheelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toWorkspaceToolkitTiles
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolDesignTheme
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.transformers.search
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.transformers.workspaceTools
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolkitToolBottomSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.rememberOverviewNativeAd
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolWorkspace
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.constants.AdsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.transformers.nativeAdUnitIdForBuild
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.MessageToastHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellSearch
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful Play workspace screen. Connects [ToolkitTilesViewModel] and the Play tool ViewModels,
 * handles Quick Settings tile requests and overview native ad loading, and reports screen tracking
 * under [PLAY_SCREEN].
 */
@Composable
fun PlayScreen() {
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
        catalogState.workspaceTools(toolIds = PlayWorkspaceConstants.TOOL_IDS)
    }
    val coin: CoinFlipToolViewModel = koinViewModel()
    val dice: DiceRollToolViewModel = koinViewModel()
    val random: RandomNumberToolViewModel = koinViewModel()
    val wheel: WheelToolViewModel = koinViewModel()
    val flip by coin.state.collectAsStateWithLifecycle()
    val roll by dice.state.collectAsStateWithLifecycle()
    val pick by random.state.collectAsStateWithLifecycle()
    val spin by wheel.state.collectAsStateWithLifecycle()
    val query = LocalShellSearch.current?.query.orEmpty()
    val overviewAd = rememberOverviewNativeAd(
        placementKey = PlayWorkspaceConstants.OVERVIEW_AD_PLACEMENT_KEY,
        adUnitId = nativeAdUnitIdForBuild(releaseId = AdsConstants.NATIVE_AD_UNIT_ID),
        enabled = query.isBlank(),
    )
    ScreenHost(screen = PLAY_SCREEN) {
        PlayScreenContent(
            coin = flip,
            dice = roll,
            random = pick,
            wheel = spin,
            padding = contentPadding(),
            searchQuery = query,
            onFlip = { coin.onEvent(CoinFlipToolEvent.Flip) },
            onRoll = { dice.onEvent(DiceRollToolEvent.Roll) },
            catalogTools = catalogTools,
            onAddTile = { requestKey ->
                catalogViewModel.onEvent(ToolkitTilesEvent.AddTileClicked(requestKey = requestKey))
            },
            overviewAd = overviewAd,
        )
    }
}

/**
 * Stateless Play workspace content rendering the Chance card group, the optional native ad slot
 * below it, the Toys section for Bell, and the selected tool sheet.
 */
@Composable
internal fun PlayScreenContent(
    coin: CoinFlipToolUiState,
    dice: DiceRollToolUiState,
    random: RandomNumberToolUiState,
    wheel: WheelToolUiState,
    padding: PaddingValues,
    searchQuery: String = "",
    onFlip: () -> Unit = {},
    onRoll: () -> Unit = {},
    catalogTools: List<ToolkitTile> = remember {
        PlayWorkspaceConstants.TOOL_IDS.toWorkspaceToolkitTiles()
    },
    onAddTile: (String?) -> Unit = {},
    overviewAd: (@Composable () -> Unit)? = null,
) {
    ToolDesignTheme {
        var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
        val resources = LocalResources.current
        val query = searchQuery.trim()
        val tools = remember(catalogTools, query, resources) {
            catalogTools.search(query = query, text = resources::getString)
        }
        val bellTile = tools.firstOrNull { it.id == ToolkitTileIds.BELL }

        val exposure: ToolExposure = rememberToolExposure(
            workspace = PLAY_WORKSPACE,
            toolOrder = PlayWorkspaceConstants.TOOL_IDS,
        )
        CompositionLocalProvider(LocalToolExposure provides exposure) {
        ToolWorkspace(padding = padding) {
            if (tools.isEmpty()) Text(text = stringResource(id = R.string.tiles_filter_empty))
            if (tools.any { it.id != ToolkitTileIds.BELL }) {
                PlayChanceSection(
                    tools = tools,
                    coin = coin,
                    dice = dice,
                    random = random,
                    wheel = wheel,
                    onFlip = onFlip,
                    onRoll = onRoll,
                    onOpenTool = { tileId -> selectedId = tileId },
                )
            }
            if (query.isBlank() && tools.isNotEmpty()) overviewAd?.invoke()
            bellTile?.let { tile ->
                PlayBellCard(
                    tile = tile,
                    onOpen = { selectedId = tile.id },
                )
            }
        }
        }

        catalogTools.firstOrNull { it.id == selectedId }?.let { tile ->
            ToolkitToolBottomSheet(
                tile = tile,
                onClose = { selectedId = null },
                onAddTile = { onAddTile(tile.requestKey) },
                onSetupTile = {},
            )
        }
    }
}

/** The list ID Play reports its cards' exposure under, as `tool_used` names the workspace. */
private const val PLAY_WORKSPACE: String = "play"
