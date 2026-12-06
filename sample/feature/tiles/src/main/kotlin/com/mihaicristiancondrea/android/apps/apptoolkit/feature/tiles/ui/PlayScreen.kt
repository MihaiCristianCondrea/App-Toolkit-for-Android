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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.CoinFlipToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.DiceRollToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.RandomNumberToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.WheelToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.rememberOverviewNativeAd
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ChanceCard
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.constants.AdsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolDesignTheme
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.backgroundShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.iconColors
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.models.CoinSide
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileIcon
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetLabel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetNote
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetValue
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.AnimatedWidgetValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility
import android.widget.Toast
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.transformers.workspaceTools
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.RequestQuickSettingsTileEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.contracts.CoinFlipToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.contracts.DiceRollToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.WorkspaceToolIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toWorkspaceToolkitTiles
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.states.CoinFlipToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.states.DiceRollToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.states.RandomNumberToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.states.WheelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolkitToolBottomSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolWorkspace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.views.DecisionWheelVisual
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.coinflip.views.CoinFlipTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.diceroll.views.DiceRollTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.PLAY_SCREEN
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.transformers.nativeAdUnitIdForBuild
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.MessageToastHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellSearch
import org.koin.compose.viewmodel.koinViewModel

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
    val catalogTools = androidx.compose.runtime.remember(catalogState.categories) {
        catalogState.workspaceTools(toolIds = WorkspaceToolIds.PLAY)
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
        placementKey = "play_overview",
        adUnitId = nativeAdUnitIdForBuild(AdsConstants.NATIVE_AD_UNIT_ID),
        enabled = query.isBlank(),
    )
    ScreenHost(screen = PLAY_SCREEN) {
        PlayScreenContent(
            flip,
            roll,
            pick,
            spin,
            contentPadding(),
            query,
            overviewAd = overviewAd,
            onFlip = { coin.onEvent(CoinFlipToolEvent.Flip) },
            onRoll = { dice.onEvent(DiceRollToolEvent.Roll) },
            catalogTools = catalogTools,
            onAddTile = { requestKey -> catalogViewModel.onEvent(ToolkitTilesEvent.AddTileClicked(requestKey)) },
        )
    }
}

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
    catalogTools: List<ToolkitTile> = androidx.compose.runtime.remember { WorkspaceToolIds.PLAY.toWorkspaceToolkitTiles() },
    onAddTile: (String?) -> Unit = {},
    overviewAd: (@Composable () -> Unit)? = null,
) {
    ToolDesignTheme {

        var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
        val resources = LocalResources.current
        val query = searchQuery.trim()
        val tools = androidx.compose.runtime.remember(catalogTools, query, resources) {
            if (query.isBlank()) catalogTools
            else catalogTools.filter {
                resources.getString(it.titleResId).contains(query, true) ||
                    resources.getString(it.summaryResId).contains(query, true)
            }
        }
        val bellTile = tools.firstOrNull { it.id == ToolkitTileIds.BELL }
        ToolWorkspace(padding) {
            if (tools.isEmpty()) Text(stringResource(R.string.tiles_filter_empty))
            if (tools.any { it.id != ToolkitTileIds.BELL }) ToolSection(stringResource(R.string.section_chance), ToolSymbols.Rounded.Casino, Modifier) {
                // The kit's Chance group (marketing/ui/src/screens/play.js): every card on the secondary container,
                // 28 dp on the group's outer corners and 8 dp between cards.
                Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                    val wheelTile = tools.firstOrNull { it.id == ToolkitTileIds.DECISION_WHEEL }
                    val randomTile = tools.firstOrNull { it.id == ToolkitTileIds.RANDOM_NUMBER }
                    val pair = tools.filter { it.id == ToolkitTileIds.COIN_FLIP || it.id == ToolkitTileIds.DICE_ROLL }
                    val rows = listOfNotNull(wheelTile, randomTile).size + if (pair.isEmpty()) 0 else 1
                    var row = 0
                    val outer = MaterialTheme.shapes.extraLarge
                    val inner = MaterialTheme.shapes.small
                    fun corners(): RoundedCornerShape {
                        val first = row == 0
                        val last = row == rows - 1
                        row++
                        return RoundedCornerShape(
                            topStart = if (first) outer.topStart else inner.topStart,
                            topEnd = if (first) outer.topEnd else inner.topEnd,
                            bottomEnd = if (last) outer.bottomEnd else inner.bottomEnd,
                            bottomStart = if (last) outer.bottomStart else inner.bottomStart,
                        )
                    }
                    wheelTile?.let { tile ->
                        ChanceCard(onClick = { selectedId = tile.id }, shape = corners()) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                                    WidgetLabel(stringResource(tile.titleResId), letterSpacing = 0.8f)
                                    Text(wheel.winner ?: stringResource(R.string.wheel_ready),
                                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp), fontWeight = FontWeight.Medium)
                                    val count = wheel.choices.size.takeIf { it >= 2 } ?: 2
                                    Text(pluralStringResource(R.plurals.widget_wheel_choices, count, count), style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp))
                                }
                                DecisionWheelVisual(wheel, compact = true)
                            }
                        }
                    }
                    randomTile?.let { tile ->
                        val gold = tile.icon.iconColors()
                        ChanceCard(onClick = { selectedId = tile.id }, shape = corners()) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large)) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                                    WidgetLabel(stringResource(tile.titleResId))
                                    AnimatedWidgetValue(random.result?.toString() ?: "?", size = 48)
                                    WidgetNote(stringResource(R.string.tool_random_range, random.minimum.toLongOrNull() ?: 1L, random.maximum.toLongOrNull() ?: 100L), ToolkitTileIcon.Compass.iconColors().content)
                                }
                                Box(Modifier.size(88.dp).clip(tile.icon.backgroundShape()).background(lerp(MaterialTheme.colorScheme.surfaceContainerLowest, gold.container, .35f)), contentAlignment = Alignment.Center) {
                                    Icon(ToolSymbols.Numbers, null, Modifier.size(40.dp), tint = gold.content)
                                }
                            }
                        }
                    }
                    if (pair.isNotEmpty()) {
                        val shape = corners()
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
                            pair.forEachIndexed { index, tile ->
                                val cell = RoundedCornerShape(
                                    topStart = if (index == 0) shape.topStart else inner.topStart, topEnd = if (index == pair.lastIndex) shape.topEnd else inner.topEnd,
                                    bottomEnd = if (index == pair.lastIndex) shape.bottomEnd else inner.bottomEnd, bottomStart = if (index == 0) shape.bottomStart else inner.bottomStart,
                                )
                                ChanceCard(onClick = { selectedId = tile.id }, shape = cell, modifier = Modifier.weight(1f).fillMaxHeight(), centered = true) {
                                    WidgetLabel(stringResource(tile.titleResId), Modifier.align(Alignment.Start))
                                    if (tile.id == ToolkitTileIds.COIN_FLIP) {
                                        // Both visuals sit in the same 128 dp stage, so the two cards' values line up.
                                        Box(Modifier.size(128.dp), contentAlignment = Alignment.Center) { CoinFlipTool(coin.side, coin.request, onFlip, compact = true) }
                                        WidgetValue(stringResource(if (coin.side == CoinSide.Heads) R.string.tile_service_heads else R.string.tile_service_tails), size = 24)
                                        WidgetNote(stringResource(R.string.widget_coin_note), ToolkitTileIcon.Compass.iconColors().content)
                                    } else {
                                        Box(Modifier.size(128.dp), contentAlignment = Alignment.Center) { DiceRollTool(result = dice.result, rollRequest = dice.request, onRoll = onRoll, compact = true) }
                                        WidgetValue(stringResource(R.string.widget_dice_value), size = 24)
                                        WidgetNote(stringResource(R.string.widget_dice_note), ToolkitTileIcon.Compass.iconColors().content)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (query.isBlank() && tools.isNotEmpty()) overviewAd?.invoke()
            bellTile?.let { tile ->
                ToolSection(stringResource(R.string.section_toys), ToolSymbols.Rounded.Toys, Modifier) {
                    val gold = tile.icon.iconColors()
                    val scheme = MaterialTheme.colorScheme
                    Surface(
                        onClick = { selectedId = tile.id },
                        modifier = Modifier.fillMaxWidth().animateVisibility(),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = scheme.surfaceContainerHigh,
                    ) {
                        Column(
                            modifier = Modifier.padding(MaterialTheme.spacing.large),
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            WidgetLabel(stringResource(tile.titleResId), Modifier.align(Alignment.Start))
                            Box(
                                Modifier.size(88.dp).clip(tile.icon.backgroundShape())
                                    .background(lerp(scheme.surfaceContainerHighest, gold.container, .26f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(ToolSymbols.Notifications, null, Modifier.size(40.dp), tint = gold.content)
                            }
                            WidgetNote(stringResource(R.string.bell_card_note), gold.content)
                        }
                    }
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
