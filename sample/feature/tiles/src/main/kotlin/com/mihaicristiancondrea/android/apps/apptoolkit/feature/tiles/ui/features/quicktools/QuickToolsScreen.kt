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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools

import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.ToolkitTilesViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.RequestQuickSettingsTileEffect
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.CompassToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.contracts.CompassToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.FlashDimmerToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.contracts.FlashDimmerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.LevelToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.contracts.LevelToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.states.LiveToolsUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.views.QuickToolsCatalog
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolDesignTheme
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.ToolNativeAdViewFactory
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.MessageToastHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.messages.UiMessage
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.LocalNativeAdViewFactory
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellSearch
import org.koin.compose.viewmodel.koinViewModel
import kotlinx.collections.immutable.ImmutableList

/**
 * Stateful Quick Tools workspace screen. Coordinates [ToolkitTilesViewModel], live sensor and
 * flashlight overview ViewModels, Quick Settings tile addition requests, screen tracking under
 * [AppScreenTracking.Screens.QUICK_TOOLS], and tab search queries.
 *
 * @param footer Optional host content rendered after the final section while no search query is
 * active.
 * @param onAddPaintChipsWidget Asks the launcher to add the Paint Chips widget and returns whether
 * it accepted; the Material Colors sheet offers it when not null.
 * @param revealFooterRequest Non-zero request token that scrolls to the [footer] section once
 * the workspace shows it, such as when the App Icons widget opens More apps, then passes the
 * handled token to [onFooterRevealed].
 * @param footerAvailable Whether [footer] can render content: `null` while loading, `true` when
 * ready to lay out and scroll to, and `false` when unavailable.
 */
@Composable
fun QuickToolsScreen(
    footer: @Composable () -> Unit = {},
    onAddPaintChipsWidget: (() -> Boolean)? = null,
    revealFooterRequest: Int = 0,
    footerAvailable: Boolean? = true,
    onFooterRevealed: (Int) -> Unit = {},
) {
    val compass: CompassToolViewModel = koinViewModel(key = "overview-compass")
    val level: LevelToolViewModel = koinViewModel(key = "overview-level")
    val flash: FlashDimmerToolViewModel = koinViewModel()
    LifecycleStartEffect(flash) {
        onStopOrDispose { flash.onEvent(FlashDimmerToolEvent.Dismiss) }
    }
    val headingState = compass.state.collectAsStateWithLifecycle()
    val tiltState = level.state.collectAsStateWithLifecycle()
    val torchState = flash.state.collectAsStateWithLifecycle()
    LifecycleStartEffect(compass, level) {
        compass.onEvent(CompassToolEvent.StartSensor)
        level.onEvent(LevelToolEvent.StartSensor)
        onStopOrDispose {
            compass.onEvent(CompassToolEvent.StopSensor)
            level.onEvent(LevelToolEvent.StopSensor)
        }
    }
    val viewModel: ToolkitTilesViewModel = koinViewModel()
    val state: ToolkitTilesUiState by viewModel.state.collectAsStateWithLifecycle()
    val messages: ImmutableList<UiMessage> by viewModel.messages.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(viewModel, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onEvent(ToolkitTilesEvent.Refresh)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    RequestQuickSettingsTileEffect(
        pendingRequestKey = state.pendingTileRequest,
        onRequestLaunched = { viewModel.onEvent(ToolkitTilesEvent.TileRequestLaunched) },
        onRequestFinished = { requestKey, result ->
            viewModel.onEvent(
                ToolkitTilesEvent.TileRequestFinished(
                    requestKey = requestKey,
                    result = result,
                ),
            )
        },
    )

    MessageToastHost(
        messages = messages,
        onShown = viewModel::messageShown,
        errorDuration = Toast.LENGTH_SHORT,
    )

    val shellSearch = LocalShellSearch.current
    LaunchedEffect(revealFooterRequest) {
        if (revealFooterRequest > 0 && !shellSearch?.query.isNullOrEmpty()) {
            shellSearch.query = ""
        }
    }

    ScreenHost(screen = AppScreenTracking.Screens.QUICK_TOOLS, status = state.categories) {
        CompositionLocalProvider(
            LocalNativeAdViewFactory provides remember { ToolNativeAdViewFactory() },
        ) {
            QuickToolsScreenContent(
                state = state,
                contentPadding = contentPadding(),
                onEvent = viewModel::onEvent,
                searchQuery = shellSearch?.query.orEmpty(),
                live = {
                    val heading = headingState.value
                    val tilt = tiltState.value
                    val torch = torchState.value
                    LiveToolsUiState(
                        heading = heading.azimuth,
                        pitch = tilt.pitch,
                        roll = tilt.roll,
                        torch = torch.torch,
                    )
                },
                onFlashLevel = { levelValue ->
                    flash.onEvent(FlashDimmerToolEvent.LevelChanged(level = levelValue))
                },
                footer = footer,
                onAddPaintChipsWidget = onAddPaintChipsWidget,
                revealFooterRequest = revealFooterRequest,
                footerAvailable = footerAvailable,
                onFooterRevealed = onFooterRevealed,
            )
        }
    }
}

/**
 * Stateless Quick Tools workspace content rendering the loading or error state, or the filtered
 * [QuickToolsCatalog] with live overview cards and tool sheets.
 *
 * @param state Shared catalogue state from [ToolkitTilesViewModel].
 * @param contentPadding Shell inset padding reserved inside the scrolling workspace.
 * @param onEvent Dispatches retry, add-tile, and tile setup events.
 * @param searchQuery Active tab search query. Non-blank values show results from all workspaces.
 * @param live Supplies live compass, level, and flashlight readings.
 * @param onFlashLevel Dispatches torch brightness changes from the Flashlight overview card.
 * @param footer Host content drawn after the last section while [searchQuery] is blank.
 * @param onAddPaintChipsWidget Offered by the Material Colors sheet when not null.
 * @param revealFooterRequest Non-zero request token that scrolls the [footer] section into view,
 * then passes the handled token to [onFooterRevealed].
 * @param footerAvailable Whether [footer] can render content (`null` while loading).
 */
@Composable
internal fun QuickToolsScreenContent(
    state: ToolkitTilesUiState,
    contentPadding: PaddingValues,
    onEvent: (ToolkitTilesEvent) -> Unit,
    searchQuery: String = "",
    live: () -> LiveToolsUiState = { LiveToolsUiState() },
    onFlashLevel: (Int) -> Unit = {},
    footer: @Composable () -> Unit = {},
    onAddPaintChipsWidget: (() -> Boolean)? = null,
    revealFooterRequest: Int = 0,
    footerAvailable: Boolean? = true,
    onFooterRevealed: (Int) -> Unit = {},
) {
    ToolDesignTheme {
        ScreenStateHandler(
            state = state.categories,
            contentPadding = contentPadding,
            onRetry = { onEvent(ToolkitTilesEvent.Load) },
            showAd = false,
        ) { ready ->
            QuickToolsCatalog(
                categories = ready.value,
                contentPadding = contentPadding,
                onEvent = onEvent,
                searchQuery = searchQuery,
                live = live,
                onFlashLevel = onFlashLevel,
                footer = footer,
                onAddPaintChipsWidget = onAddPaintChipsWidget,
                revealFooterRequest = revealFooterRequest,
                footerAvailable = footerAvailable,
                onFooterRevealed = onFooterRevealed,
            )
        }
    }
}
