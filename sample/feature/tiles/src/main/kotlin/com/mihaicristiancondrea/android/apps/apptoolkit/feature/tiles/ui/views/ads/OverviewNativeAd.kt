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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.LocalNativeAdViewFactory
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.rememberAdsEnabled
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.rememberNativeAdCache
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.rememberNativeAdState

/**
 * Loads the screen's native ad and exposes a slot once it is ready. Hiding the slot through
 * [enabled] keeps its cached ad so the overview can restore its full height in the same frame.
 */
@Composable
internal fun rememberOverviewNativeAd(
    placementKey: String,
    adUnitId: String,
    enabled: Boolean,
): (@Composable () -> Unit)? {
    val showAds = rememberAdsEnabled()
    val cache = rememberNativeAdCache()
    if (!enabled && showAds) return null

    val state = rememberNativeAdState(
        adUnitId = adUnitId,
        enabled = showAds,
        slotName = placementKey,
        cache = cache,
        cacheKey = placementKey,
    )
    val factory = remember { ToolNativeAdViewFactory() }
    if (!showAds || state.ad == null) return null

    val content: @Composable () -> Unit = {
        CompositionLocalProvider(LocalNativeAdViewFactory provides factory) {
            ToolNativeAdCard(
                adUnitId = adUnitId,
                cache = cache,
                cacheKey = placementKey,
            )
        }
    }
    return content
}
