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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.repositories.ConsentRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.constants.DataStoreQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.slots.NoDataAdContent
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.local.AdsPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.local.DefaultAdsPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.remote.AdsSdkInitializer
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.remote.DefaultAdsSdkInitializer
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.repositories.AdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.repositories.DefaultAdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.di.constants.AdsQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.AdsSettingsViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.AdLoadReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.controllers.AppOpenAdController
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.launchers.AppOpenAdLauncher
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.NoDataAdSlot
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose

/**
 * Binds ad settings, SDK initialization, the App Open ad controller and its launcher, the reporter ad slots log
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

    single<AdsSdkInitializer> {
        DefaultAdsSdkInitializer(
            context = get(),
            dispatchers = get(),
            adMobAppIdDataSource = get(),
            diagnostics = get(),
        )
    }

    single<AppOpenAdController> {
        AppOpenAdController(
            dispatchers = get(),
            adsSdkInitializer = get(),
            adsSettingsRepository = get(),
            diagnostics = get(),
            canRequestAds = get<ConsentRepository>().canRequestAds,
        )
    } onClose { controller -> controller?.close() }

    single { AppOpenAdLauncher(application = androidApplication(), controller = inject()) }

    single<AdsSettingsRepository> {
        DefaultAdsSettingsRepository(
            preferences = get(),
            diagnostics = get(),
        )
    }

    single { AdLoadReporter(diagnostics = get(), buildInfo = get()) }

    single<NoDataAdContent> {
        NoDataAdContent { modifier, adContent -> NoDataAdSlot(modifier = modifier, adContent = adContent) }
    }

    viewModel {
        AdsSettingsViewModel(
            repository = get(),
            consentRepository = get(),
            telemetryRepository = get(),
            showDisplayAdsSwitch = get<BuildInfo>().isDebugBuild,
        )
    }
}
