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

package com.mihaicristiancondrea.android.libs.apptoolkit.di

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.di.clipboardModule
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.di.deviceInfoModule
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.di.documentModule
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.di.installedAppsModule
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.modules.corePlatformModule
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.di.telemetryModule
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.dataStoreModule
import com.mihaicristiancondrea.android.libs.apptoolkit.core.network.data.remote.client.KtorClient
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.LegalLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.di.adsIntegrationModule
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.di.consentModule
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.gms.di.googlePlayServicesModule
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.di.updateModule
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Assembles shared providers, default legal links, networking, and ads, consent, GMS, and update
 * integrations for the host graph. Preference bindings come once from `:library:core:datastore`,
 * and shared ad reporting is supplied here rather than required from each host.
 *
 * @param defaultAdsEnabled Fresh-install ads default; saved preferences take priority.
 */
fun appToolkitFoundationModules(
    hostBuildConfig: AppToolkitHostBuildConfig,
    defaultAdsEnabled: Boolean = true,
): List<Module> =
    listOf(
        telemetryModule,
        clipboardModule,
        deviceInfoModule,
        documentModule,
        installedAppsModule,
        dataStoreModule,
        corePlatformModule(hostBuildConfig = hostBuildConfig),
        legalLinksModule,
        networkModule(hostBuildConfig = hostBuildConfig),
        consentModule,
        adsIntegrationModule(defaultAdsEnabled = defaultAdsEnabled),
        updateModule,
        googlePlayServicesModule,
    )

/** Default [LegalLinks] shared across feature and settings modules; hosts override it by load order. */
private val legalLinksModule: Module = module {
    single { LegalLinks() }
}

/** `:library:core:network` has no Koin dependency, so the Toolkit graph binds its client here. */
private fun networkModule(hostBuildConfig: AppToolkitHostBuildConfig): Module = module {
    single { KtorClient.createClient(enableLogging = hostBuildConfig.isDebugBuild) }
}
