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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.di

import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.local.DefaultDeveloperAppsLocalDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.local.DeveloperAppsLocalDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.DefaultDeveloperAppsRemoteDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.remote.DeveloperAppsRemoteDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.repositories.DefaultDeveloperAppsRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.repositories.DeveloperAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.constants.AppToolkitDiConstants
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

val catalogModule: Module = module {
    single<DeveloperAppsLocalDataSource> {
        DefaultDeveloperAppsLocalDataSource(
            cacheFile = androidContext().filesDir.resolve("developer_apps/catalogue.json"),
            json = Json { ignoreUnknownKeys = true },
            dispatchers = get(),
        )
    }

    single<DeveloperAppsRepository> {
        DefaultDeveloperAppsRepository(
            remoteDataSource = get(),
            diagnostics = get(),
            localDataSource = get(),
        )
    }

    single<DeveloperAppsRemoteDataSource> {
        DefaultDeveloperAppsRemoteDataSource(
            client = get(),
            baseUrl = get(qualifier = named(name = AppToolkitDiConstants.ANDROID_APPS_METADATA_API_BASE_URL)),
        )
    }
}
