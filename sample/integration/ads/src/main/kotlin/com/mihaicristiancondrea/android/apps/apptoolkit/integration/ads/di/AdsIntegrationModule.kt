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

package com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.di

import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.constants.AdsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.integration.ads.data.transformers.nativeAdUnitIdForBuild
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.di.constants.AdsQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

val adsIntegrationModule: Module = module {
    single<AdsConfig>(named(name = AdsQualifiers.NATIVE_AD)) {
        AdsConfig(bannerAdUnitId = nativeAdUnitIdForBuild(AdsConstants.NATIVE_AD_UNIT_ID))
    }

    single<AdsConfig>(named(name = AdsQualifiers.NO_DATA_NATIVE_AD)) {
        AdsConfig(bannerAdUnitId = nativeAdUnitIdForBuild(AdsConstants.NO_DATA_NATIVE_AD_UNIT_ID))
    }

    single<AdsConfig>(named(name = AdsQualifiers.BOTTOM_NAV_BAR_NATIVE_AD)) {
        AdsConfig(
            bannerAdUnitId = nativeAdUnitIdForBuild(AdsConstants.BOTTOM_NAV_BAR_NATIVE_AD_UNIT_ID),
        )
    }

    single<AdsConfig>(named(name = AdsQualifiers.HELP_NATIVE_AD)) {
        AdsConfig(bannerAdUnitId = nativeAdUnitIdForBuild(AdsConstants.HELP_NATIVE_AD_UNIT_ID))
    }

    single<AdsConfig>(named(name = AdsQualifiers.SUPPORT_NATIVE_AD)) {
        AdsConfig(bannerAdUnitId = nativeAdUnitIdForBuild(AdsConstants.SUPPORT_NATIVE_AD_UNIT_ID))
    }
}
