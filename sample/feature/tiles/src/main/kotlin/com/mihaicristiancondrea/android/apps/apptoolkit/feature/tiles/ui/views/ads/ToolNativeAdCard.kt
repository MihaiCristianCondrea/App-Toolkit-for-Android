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

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.KitShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdCallToActionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPresentation
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.rememberNativeAdBadgeShape
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.NativeAdCache
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.NativeAdSlot

/**
 * The tool overviews' ad, laid out by [ToolNativeAdViewFactory] as the marketing kit draws it: a
 * "Sponsored content" title, then a card with the advertiser's icon in a nine-sided cookie and one
 * filled action. Quick Tools, Measure and Play all place this same card. [NativeAdSlot] owns the
 * ad's lifecycle; the slot draws no container of its own because the card sits under the title.
 *
 * The card is drawn in [ToolCardDefaults.sponsoredColors], a muted rosewood that no tool uses, so a
 * sponsored card never passes for a tool or for an error.
 *
 * @param cache Shares an overview's already loaded ad with the renderer.
 * @param cacheKey Identifies this placement within that screen-owned cache.
 */
@Composable
fun ToolNativeAdCard(
    modifier: Modifier = Modifier,
    adUnitId: String,
    cache: NativeAdCache? = null,
    cacheKey: Any? = null,
) {
    NativeAdSlot(
        adUnitId = adUnitId,
        cache = cache,
        cacheKey = cacheKey,
        presentation = NativeAdPresentation.Compact,
        modifier = modifier.fillMaxWidth(),
        showContainer = false,
        style = toolNativeAdStyle(),
        label = stringResource(R.string.quick_tools_sponsored_content),
    )
}

/**
 * The [NativeAdStyle] of [ToolNativeAdCard]: the icon's cookie, headline and body in the sponsored
 * colours. [ToolNativeAdViewFactory] paints the rest of the card from the same palette.
 */
@Composable
internal fun toolNativeAdStyle(): NativeAdStyle {
    val colors = ToolCardDefaults.sponsoredColors()
    return NativeAdStyle(
        badgeShape = rememberNativeAdBadgeShape(KitShape.Cookie9, 88.dp),
        badgeColor = colors.visualContainer,
        headlineColor = colors.onContainer,
        bodyColor = colors.supporting,
        iconInsetDp = 16,
        bodyMaxLines = 2,
        callToAction = NativeAdCallToActionStyle.Filled,
    )
}
