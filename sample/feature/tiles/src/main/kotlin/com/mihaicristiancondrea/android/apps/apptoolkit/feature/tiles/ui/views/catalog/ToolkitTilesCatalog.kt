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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.LiveToolsUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.QuickToolsWidgets
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolWorkspace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.imageVector
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitQuickTool
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTileCategory
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTilesListItem
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.transformers.search
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.MaterialColorsToolDialog
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolkitToolBottomSheet
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads.QuickToolsNativeAdCard
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.EmptyFilterCard
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.HiddenAdPreloaders
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.utils.constants.AdsConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.rememberAdsEnabled
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

@Composable
internal fun ToolkitTilesCatalog(
    categories: ImmutableList<ToolkitTileCategory>, state: ToolkitTilesUiState,
    contentPadding: PaddingValues, onEvent: (ToolkitTilesEvent) -> Unit, searchQuery: String,
    live: () -> LiveToolsUiState, onFlashLevel: (Int) -> Unit,
    footer: @Composable () -> Unit,
) {
    val showAds = rememberAdsEnabled()
    var selectedId by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    val resources = LocalResources.current
    // Chance and Measure have tabs of their own; Quick Tools shows the rest, Colors last.
    val filtered = remember(categories, searchQuery, resources) {
        categories.filter { it.id !in setOf("chance", "measure", "toys") }
            .toImmutableList().search(searchQuery, resources::getString)
    }
    // On torchless devices Light & signals is absent, so keep the ad after Sensors.
    val adAfterCategoryId = remember(filtered) {
        filtered.lastOrNull { it.id == "sensors" || it.id == "system" }?.id
    }
    val ad = remember { ToolkitTilesListItem.Ad("ad_trailing", AdsConstants.QUICK_TOOLS_NATIVE_AD_UNIT_ID) }
    fun open(tile: ToolkitTile) {
        selectedId = tile.id
    }
    Box(Modifier.fillMaxSize()) {
        ToolWorkspace(contentPadding, footer = { if (searchQuery.isBlank()) footer() }) {
            if (filtered.isEmpty()) EmptyFilterCard()
            filtered.forEach { category ->
                Box {
                    ToolSection(stringResource(category.titleResId), when (category.id) {
                        "sensors" -> ToolSymbols.Rounded.Sensors
                        "system" -> ToolSymbols.Rounded.FlashlightOn
                        "sound" -> ToolSymbols.Rounded.Speaker
                        "wellbeing" -> ToolSymbols.Rounded.SelfImprovement
                        "colors" -> ToolSymbols.Rounded.Palette
                        else -> category.icon.imageVector()
                    }) {
                        QuickToolsWidgets(category.tiles, live, ::open, onFlashLevel)
                    }
                }
                if (category.id == adAfterCategoryId && showAds && searchQuery.isBlank() && ad.id in state.loadedAdIds) {
                    QuickToolsNativeAdCard(adUnitId = ad.adUnitId,
                        initiallyLoaded = true,
                        onStatusChanged = { onEvent(ToolkitTilesEvent.AdStatusChanged(ad.id, it)) })
                }
            }
        }
        if (adAfterCategoryId != null && showAds && searchQuery.isBlank() && ad.id !in state.loadedAdIds) {
            HiddenAdPreloaders(adItems = persistentListOf(ad), onEvent = onEvent)
        }
    }
    val tile = remember(categories, selectedId) {
        if (selectedId == null) null else categories.flatMap { it.tiles }.firstOrNull { it.id == selectedId }
    }
    if (tile?.quickTool == ToolkitQuickTool.MaterialColors) {
        MaterialColorsToolDialog(onClose = { selectedId = null })
    } else if (tile != null) {
        ToolkitToolBottomSheet(tile, onClose = { selectedId = null },
            onAddTile = { onEvent(ToolkitTilesEvent.AddTileClicked(tile.requestKey)) },
            onSetupTile = { onEvent(ToolkitTilesEvent.TileSetupClicked(tile.id)) })
    }
}
