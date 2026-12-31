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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.rememberToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.QuickToolsWorkspaceConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.constants.QuickToolsCatalogConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.mappers.quickToolsSectionIcon
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.states.LiveToolsUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.transformers.quickToolsAdAfterCategoryId
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.transformers.quickToolsCategories
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolkitToolBottomSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.ToolNativeAdCard
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolWorkspace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.search.ToolWorkspaceSearch
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.constants.AdsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.transformers.nativeAdUnitIdForBuild
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.rememberAdsEnabled
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.states.rememberNativeAdCache
import kotlinx.collections.immutable.ImmutableList

/**
 * Renders the scrollable Quick Tools workspace sections, the screen-cached native ad placement,
 * the host footer when not searching, and the selected tool sheet or Material Colors dialog.
 *
 * @param categories Full catalogue published by `ToolkitTilesViewModel`; categories owned by other
 * workspaces are excluded before rendering.
 * @param contentPadding Padding supplied by the surrounding app shell.
 * @param onEvent Dispatches tile add and setup actions back to `ToolkitTilesViewModel`.
 * @param searchQuery Active tab search text. A non-blank query shows shared search results.
 * @param live Supplies current live sensor and flashlight readings for overview cards.
 * @param onFlashLevel Applies flashlight dimming gestures from the Flashlight overview card.
 * @param footer Host content placed after the final section while [searchQuery] is blank.
 * @param revealFooterRequest Non-zero request token that scrolls the footer section into view,
 * then passes the handled token to [onFooterRevealed].
 * @param footerAvailable Whether [footer] can render content (`null` while loading).
 * @param onAddPaintChipsWidget Offered by the Material Colors dialog when available.
 */
@Composable
internal fun QuickToolsCatalog(
    categories: ImmutableList<ToolkitTileCategory>,
    contentPadding: PaddingValues,
    onEvent: (ToolkitTilesEvent) -> Unit,
    searchQuery: String,
    live: () -> LiveToolsUiState,
    onFlashLevel: (Int) -> Unit,
    footer: @Composable () -> Unit,
    onAddPaintChipsWidget: (() -> Boolean)? = null,
    revealFooterRequest: Int = 0,
    footerAvailable: Boolean? = true,
    onFooterRevealed: (Int) -> Unit = {},
) {
    val showAds = rememberAdsEnabled()
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(revealFooterRequest) {
        if (revealFooterRequest > 0) {
            selectedId = null
        }
    }
    val filtered = remember(categories) { categories.quickToolsCategories() }
    val adAfterCategoryId = remember(filtered) {
        filtered.quickToolsAdAfterCategoryId()
    }
    val adUnitId = remember {
        nativeAdUnitIdForBuild(releaseId = AdsConstants.QUICK_TOOLS_NATIVE_AD_UNIT_ID)
    }
    val adCache = rememberNativeAdCache()
    fun open(tile: ToolkitTile) {
        selectedId = tile.id
    }

    val toolOrder: List<String> = remember(categories) { categories.flatMap { category -> category.tiles.map { it.id } } }
    val exposure: ToolExposure = rememberToolExposure(workspace = QuickToolsWorkspaceConstants.QUICK_TOOLS_WORKSPACE, toolOrder = toolOrder)
    ToolWorkspaceSearch(
        query = searchQuery,
        catalogue = Loadable.Ready(value = categories),
        workspace = QuickToolsWorkspaceConstants.QUICK_TOOLS_WORKSPACE,
        workspaceTools = remember(filtered) { filtered.flatMap { category -> category.tiles.map { it.id } } },
        padding = contentPadding,
        onEvent = onEvent,
        onAddPaintChipsWidget = onAddPaintChipsWidget,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalToolExposure provides exposure) {
                ToolWorkspace(
                    padding = contentPadding,
                    modifier = Modifier.testTag("workspace_quick_tools"),
                    footer = footer,
                    revealFooterRequest = revealFooterRequest,
                    footerAvailable = footerAvailable,
                    onFooterRevealed = onFooterRevealed,
                ) {
                    if (filtered.isEmpty()) EmptyFilterCard()
                    filtered.forEach { category ->
                        Box {
                            ToolSection(
                                title = stringResource(id = category.titleResId),
                                icon = category.quickToolsSectionIcon(),
                                accent = category.accent,
                            ) {
                                QuickToolsWidgets(
                                    tools = category.tiles,
                                    live = live,
                                    onOpen = ::open,
                                    onLevel = onFlashLevel,
                                )
                            }
                        }
                        if (category.id == adAfterCategoryId && showAds) {
                            ToolNativeAdCard(
                                adUnitId = adUnitId,
                                cache = adCache,
                                cacheKey = QuickToolsCatalogConstants.NATIVE_AD_CACHE_KEY,
                            )
                        }
                    }
                }
            }
        }
    }

    val tile = remember(categories, selectedId) {
        if (selectedId == null) {
            null
        } else {
            categories.flatMap { it.tiles }.firstOrNull { it.id == selectedId }
        }
    }
    if (tile != null) {
        ToolkitToolBottomSheet(
            tile = tile,
            onClose = { selectedId = null },
            onAddPaintChipsWidget = onAddPaintChipsWidget,
            onAddTile = { onEvent(ToolkitTilesEvent.AddTileClicked(requestKey = tile.requestKey)) },
            onSetupTile = { onEvent(ToolkitTilesEvent.TileSetupClicked(tileId = tile.id)) },
        )
    }
}
