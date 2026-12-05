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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.di

import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.DataStoreQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.providers.NoDataAdContent
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.AppOpenAdController
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.AdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.BuildInfoRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.repositories.DefaultAdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.AdsSettingsViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.local.AdsPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.local.DefaultAdsPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.AdLoadReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.NoDataNativeAdCard
import org.koin.compose.koinInject
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose

/**
 * Binds ad settings and the controller to one shared ads source, the reporter the ad slots log
 * failures through, and the [NoDataAdContent] that `NoDataScreen` shows. Hosts supply placement
 * configuration separately: the no-data ad reads the [AdsConfig] bound with
 * [AdsQualifiers.NO_DATA_NATIVE_AD].
 *
 * @param defaultAdsEnabled Used only when storage contains no ads enablement choice.
 */
fun adsIntegrationModule(defaultAdsEnabled: Boolean = true): Module = module {
    single<AdsPreferencesDataSource> {
        DefaultAdsPreferencesDataSource(
            dataStore = get(qualifier = named(name = DataStoreQualifiers.SETTINGS)),
            dispatchers = get(),
            defaultAdsEnabled = defaultAdsEnabled,
            diagnostics = get(),
        )
    } onClose { source -> source?.close() }

    single<AppOpenAdController> {
        AppOpenAdController(
            context = get(),
            dispatchers = get(),
            adMobAppIdDataSource = get(),
            adsSettingsRepository = get(),
            diagnostics = get(),
        )
    } onClose { controller -> controller?.close() }

    single<AdsSettingsRepository> {
        DefaultAdsSettingsRepository(
            preferences = get(),
            diagnostics = get(),
        )
    }

    single { AdLoadReporter(diagnostics = get(), buildInfoRepository = get()) }

    single<NoDataAdContent> {
        NoDataAdContent { modifier ->
            NoDataNativeAdCard(
                modifier = modifier,
                adUnitId = koinInject<AdsConfig>(
                    qualifier = named(name = AdsQualifiers.NO_DATA_NATIVE_AD),
                ).bannerAdUnitId,
            )
        }
    }

    viewModel {
        AdsSettingsViewModel(
            repository = get(),
            consentRepository = get(),
            telemetryRepository = get(),
            showDisplayAdsSwitch = get<BuildInfoRepository>().isDebugBuild,
        )
    }
}
