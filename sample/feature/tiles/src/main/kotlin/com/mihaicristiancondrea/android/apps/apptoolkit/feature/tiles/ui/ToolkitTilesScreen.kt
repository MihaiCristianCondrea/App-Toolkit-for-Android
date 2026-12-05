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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.CompassToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.FlashDimmerToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.LevelToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolDesignTheme
import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.LiveToolsUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.contracts.CompassToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.contracts.LevelToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.contracts.FlashDimmerToolEvent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.analytics.models.AppScreenTracking
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.adapters.requestQuickSettingsTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.QuickToolsNativeAdViewFactory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolkitTilesCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.MessageToastHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenStateHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.UiMessage
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.LocalNativeAdViewFactory
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.contentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellSearch
import kotlinx.collections.immutable.ImmutableList
import org.koin.compose.viewmodel.koinViewModel

/**
 * The Toolkit Tiles catalog. Owns [ToolkitTilesViewModel], tracking, the Quick Settings add-tile
 * request and the tab's search query, and re-reads tile membership on every resume.
 */
@Composable
fun ToolkitTilesScreen(footer: @Composable () -> Unit = {}) {
    val compass: CompassToolViewModel = koinViewModel(key = "overview-compass")
    val level: LevelToolViewModel = koinViewModel(key = "overview-level")
    val flash: FlashDimmerToolViewModel = koinViewModel()
    LifecycleStartEffect(flash) { onStopOrDispose { flash.onEvent(FlashDimmerToolEvent.Dismiss) } }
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
    val context = LocalContext.current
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

    LaunchedEffect(state.pendingTileRequest) {
        val requestKey: String = state.pendingTileRequest ?: return@LaunchedEffect
        requestQuickSettingsTile(
            context = context,
            requestKey = requestKey,
            onTileAdded = { componentName -> viewModel.onEvent(ToolkitTilesEvent.TileAdded(componentName)) },
            onResult = { outcome ->
                viewModel.onEvent(ToolkitTilesEvent.TileRequestFinished(requestKey = requestKey, outcome = outcome))
            },
        )
        viewModel.onEvent(ToolkitTilesEvent.TileRequestLaunched)
    }

    MessageToastHost(messages = messages, onShown = viewModel::messageShown, errorDuration = Toast.LENGTH_SHORT)

    ScreenHost(screen = AppScreenTracking.Screens.TOOLKIT_TILES, status = state.categories) {
        CompositionLocalProvider(
            LocalNativeAdViewFactory provides remember { QuickToolsNativeAdViewFactory() }
        ) {
            ToolkitTilesScreenContent(
                state = state,
                live = {
                    val heading = headingState.value
                    val tilt = tiltState.value
                    val torch = torchState.value
                    LiveToolsUiState(heading.azimuth, tilt.pitch, tilt.roll, torch.torch)
                },
                onFlashLevel = { flash.onEvent(FlashDimmerToolEvent.LevelChanged(it)) },
                contentPadding = contentPadding(),
                onEvent = viewModel::onEvent,
                searchQuery = LocalShellSearch.current?.query.orEmpty(),
                footer = footer,
            )
        }
    }
}

/**
 * The stateless catalog: the loading or failure state, or the filters, the categories with ad
 * cards between them, and the tool a tapped tile opens.
 *
 * @param searchQuery What the tab's search field holds; matches show expanded.
 * @param footer Drawn after the last section while nothing is searched. The app puts its "More
 * apps" carousel here, since that comes from a feature this one may not depend on.
 */
@Composable
internal fun ToolkitTilesScreenContent(
    state: ToolkitTilesUiState,
    contentPadding: PaddingValues,
    onEvent: (ToolkitTilesEvent) -> Unit,
    searchQuery: String = "",
    live: () -> LiveToolsUiState = { LiveToolsUiState() },
    onFlashLevel: (Int) -> Unit = {},
    footer: @Composable () -> Unit = {},
) {
    ToolDesignTheme {

        ScreenStateHandler(
            state = state.categories,
            contentPadding = contentPadding,
            onRetry = { onEvent(ToolkitTilesEvent.Load) },
            showAd = false,
        ) { ready ->
            ToolkitTilesCatalog(
                categories = ready.value,
                state = state,
                contentPadding = contentPadding,
                onEvent = onEvent,
                searchQuery = searchQuery,
                live = live, onFlashLevel = onFlashLevel,
                footer = footer,
            )
        }
    }
}
