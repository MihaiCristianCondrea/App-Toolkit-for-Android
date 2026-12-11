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

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.di.constants.AdsQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.rememberAdsEnabled
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig
import org.koin.compose.koinInject
import org.koin.core.qualifier.named

/**
 * The ad of `NoDataScreen`, which `adsIntegrationModule` binds as its `NoDataAdContent`.
 *
 * Without [adContent] it draws [NoDataNativeAdCard] for the ad unit bound with
 * [AdsQualifiers.NO_DATA_NATIVE_AD], which applies the ads preference, the ad unit check and SDK
 * readiness itself. A screen's own [adContent] shows only while ads are enabled, as the default ad
 * would; a native ad inside it should still be a [NativeAdSlot] so it loads under the same rules.
 */
@Composable
internal fun NoDataAdSlot(
    modifier: Modifier,
    adContent: (@Composable () -> Unit)?,
) {
    if (adContent == null) {
        NoDataNativeAdCard(
            modifier = modifier,
            adUnitId = koinInject<AdsConfig>(qualifier = named(name = AdsQualifiers.NO_DATA_NATIVE_AD)).bannerAdUnitId,
        )
        return
    }
    if (LocalInspectionMode.current || rememberAdsEnabled()) {
        Box(modifier = modifier) { adContent() }
    }
}
