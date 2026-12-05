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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.modules

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.StandardDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local.AdMobAppIdDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local.ManifestAdMobAppIdDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.DefaultInstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.InstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.constants.AppToolkitDiConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.mappers.toBuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.models.AppToolkitHostBuildConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.adapters.ClipboardWriter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.adapters.SystemClipboardWriter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.ApiHost
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Binds this module's default implementations: [StandardDispatchers] as the [DispatcherProvider],
 * the installed-apps, AdMob application ID, [ClipboardWriter] and [BuildInfo] values, and the
 * Android Apps metadata API host under [AppToolkitDiConstants.ANDROID_APPS_METADATA_API_BASE_URL].
 *
 * `appToolkitFoundationModules` includes it. Each call returns a fresh module, so separate Koin
 * graphs never share definitions.
 *
 * @param hostBuildConfig The host's build values behind [BuildInfo].
 */
fun corePlatformModule(hostBuildConfig: AppToolkitHostBuildConfig): Module = module {
    single<DispatcherProvider> { StandardDispatchers() }
    single<InstalledAppsRepository> { DefaultInstalledAppsRepository(context = get(), dispatchers = get()) }
    single<AdMobAppIdDataSource> { ManifestAdMobAppIdDataSource(context = get(), dispatchers = get()) }
    single<ClipboardWriter> { SystemClipboardWriter(context = androidContext()) }
    single<BuildInfo> { hostBuildConfig.toBuildInfo() }
    single<String>(qualifier = named(name = AppToolkitDiConstants.ANDROID_APPS_METADATA_API_BASE_URL)) {
        ApiHost.BASE_URL
    }
}
