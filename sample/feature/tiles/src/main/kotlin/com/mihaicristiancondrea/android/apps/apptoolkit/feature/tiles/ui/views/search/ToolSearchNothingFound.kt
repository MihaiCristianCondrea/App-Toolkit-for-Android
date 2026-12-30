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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.search

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.constants.AdsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.transformers.nativeAdUnitIdForBuild
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ToolSearchConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.TileIconBadge
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.suggestions.Suggestion
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.suggestions.SuggestionGroup
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.screens.NothingFoundPage
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.rememberAdsEnabled
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.states.NativeAdCache
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.TitledNativeAd
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/**
 * A search that no tool matches, with [tools] to open instead and an ad after them.
 *
 * @param adCache Keeps the ad while typing brings results and takes them away again.
 */
@Composable
internal fun ToolSearchNothingFound(
    query: String,
    tools: ImmutableList<ToolkitTile>,
    padding: PaddingValues,
    adCache: NativeAdCache,
    onOpen: (ToolkitTile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val adUnitId = remember { nativeAdUnitIdForBuild(releaseId = AdsConstants.NO_DATA_NATIVE_AD_UNIT_ID) }
    val showAds = rememberAdsEnabled()
    NothingFoundPage(
        message = stringResource(id = R.string.tiles_search_empty, query.trim()),
        illustration = { entrance -> ToolSearchPicture(modifier = entrance.padding(bottom = 20.dp)) },
        modifier = modifier,
        contentPadding = padding,
        suggestions = persistentListOf(
            SuggestionGroup(
                title = stringResource(id = R.string.tiles_search_try),
                suggestions = tools.map { tool ->
                    Suggestion(
                        label = stringResource(id = tool.titleResId),
                        mark = { markModifier ->
                            TileIconBadge(
                                icon = tool.icon,
                                accent = tool.accent,
                                modifier = markModifier,
                                size = 36.dp,
                                iconSize = 20.dp,
                            )
                        },
                        onClick = { onOpen(tool) },
                    )
                }.toImmutableList(),
            ),
        ),
        ad = if (showAds) {
            {
                TitledNativeAd(
                    adUnitId = adUnitId,
                    label = stringResource(id = R.string.quick_tools_sponsored_content),
                    cache = adCache,
                    cacheKey = ToolSearchConstants.AD_CACHE_KEY,
                )
            }
        } else {
            null
        },
    )
}
