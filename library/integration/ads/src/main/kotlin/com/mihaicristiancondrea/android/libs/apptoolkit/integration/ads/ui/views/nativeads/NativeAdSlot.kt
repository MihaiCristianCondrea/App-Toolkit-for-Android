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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalInspectionMode
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.componentEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.openEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.AdLoadReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.rememberAdsEnabled
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.rememberNativeAdState
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdSlotFailure
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPresentation
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdSlotState
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.nativeAdPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.states.NativeAdCache
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.debug.AdSlotDebugPlaceholder
import org.koin.compose.koinInject

/**
 * The single entry point for rendering a native ad anywhere in the toolkit.
 *
 * Every native ad surface goes through this composable. New surfaces add a [NativeAdPresentation]
 * rather than a new component with its own view tree, so ad policy, lifecycle, palette handling, and
 * the disclosure label live in one place.
 *
 * - Nothing is rendered until an ad is bound, so a failed load leaves no empty card behind.
 * - [onAdLoaded] reports `true` once an ad is bound and `false` when there is none, so hosts can
 *   collapse the slot together with its spacing instead of leaving a gap.
 * - The user's ads preference and a blank [adUnitId] both suppress the request entirely.
 * - Under [LocalInspectionMode] a [NativeAdPlaceholder] is drawn instead of loading anything.
 * - Inside a lazy list or grid, pass [cache] and [cacheKey] so the ad survives its item scrolling
 *   out of view instead of being destroyed and requested again; see [NativeAdCache].
 *
 * Debug builds explain empty slots; release builds leave them collapsed.
 *
 * @param adUnitId the AdMob native ad unit to request.
 * @param presentation the shape the ad takes on screen.
 * @param shape container shape when [showContainer] is `true`. Pass a segmented shape from
 * `PreferenceItemDefaults.segmentedShapes(index, count).shape` when placing the ad
 * inside a connected list.
 * @param showContainer `false` renders the ad without a card behind it.
 * @param containerColor overrides the card container. The default is an unstyled card, so the ad
 * matches ordinary content; pass a colour on screens that build their cards differently, and in
 * consumer apps whose surfaces are their own. Ignored when [showContainer] is `false`.
 * @param style the ad's finish on this screen: badge silhouette and colour, text sizes and colours,
 * and whether the call to action is a filled pill or a text button. It overrides only what it names,
 * so the default leaves the presentation exactly as it was built.
 * @param label replaces the disclosure text ("Sponsored Ad"), for a placement whose label reads as
 * a section title. It must still say the content is an ad, and it stays inside the ad view.
 * @param cache keeps the ad while the slot is out of composition. Ignored without [cacheKey].
 * @param cacheKey identifies this slot in [cache]; unique among the slots composed at one time.
 * @param onAdLoaded invoked with whether an ad is currently displayed.
 */
@Composable
fun NativeAdSlot(
    adUnitId: String,
    presentation: NativeAdPresentation,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    showContainer: Boolean = true,
    containerColor: Color = Color.Unspecified,
    style: NativeAdStyle = NativeAdStyle(),
    label: String? = null,
    cache: NativeAdCache? = null,
    cacheKey: Any? = null,
    onAdLoaded: (Boolean) -> Unit = {},
) {
    val currentOnAdLoaded: (Boolean) -> Unit by rememberUpdatedState(newValue = onAdLoaded)

    if (LocalInspectionMode.current && presentation is NativeAdPresentation.TitledGroup) {
        TitledGroupNativeAdPlaceholder(label = label, modifier = modifier)
        return
    }
    if (LocalInspectionMode.current) {
        NativeAdPlaceholder(
            presentation = presentation,
            modifier = modifier,
            shape = shape,
            showContainer = showContainer,
            containerColor = containerColor,
        )
        return
    }

    val adsEnabled: Boolean = rememberAdsEnabled()
    val reporter: AdLoadReporter = koinInject()
    val slotState: NativeAdSlotState = rememberNativeAdState(
        adUnitId = adUnitId,
        enabled = adsEnabled,
        cache = cache,
        cacheKey = cacheKey,
    )
    val nativeAd: NativeAd? = slotState.ad
    val arrivesLate = remember { nativeAd == null }

    LaunchedEffect(nativeAd) {
        currentOnAdLoaded(nativeAd != null)
    }

    if (nativeAd == null) {
        val failure: AdSlotFailure? = slotState.failure
        if (adsEnabled && failure != null && reporter.showsDebugPlaceholder) {
            AdSlotDebugPlaceholder(
                slotName = adUnitId,
                reason = failure,
                modifier = modifier,
                detail = slotState.detail,
            )
        }
        return
    }

    NativeAdSurface(
        modifier = if (presentation is NativeAdPresentation.TitledGroup) {
            modifier.openEntrance(enabled = arrivesLate)
        } else {
            modifier.componentEntrance()
        },
        shape = shape,
        showContainer = showContainer,
        containerColor = containerColor,
    ) {
        NativeAdRenderer(
            presentation = presentation,
            nativeAd = nativeAd,
            palette = nativeAdPalette(),
            style = style,
            label = label,
        )
    }
}
