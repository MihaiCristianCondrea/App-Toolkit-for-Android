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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.di

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.constants.AppToolkitDiConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.DataStoreQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.local.ChangelogPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.local.DefaultChangelogPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.remote.ChangelogRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.repositories.ChangelogRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.data.repositories.DefaultChangelogRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.domain.usecases.GetChangelogUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.changelog.ui.ChangelogViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Registers changelog loading and host storage bindings.
 *
 * The host supplies the API base URL, legacy Markdown URL, settings DataStore, telemetry and the
 * `DispatcherProvider` that runs the Markdown parse off the caller's thread.
 */
val changelogModule: Module = module {
    single<ChangelogPreferencesDataSource> {
        DefaultChangelogPreferencesDataSource(
            dataStore = get(
                qualifier = named(name = DataStoreQualifiers.SETTINGS)
            )
        )
    }
    single { ChangelogRemoteDataSource(client = get(), diagnostics = get()) }
    single<ChangelogRepository> {
        DefaultChangelogRepository(
            remoteDataSource = get(),
            apiBaseUrl = get(
                qualifier = named(name = AppToolkitDiConstants.ANDROID_APPS_METADATA_API_BASE_URL),
            ),
            legacyChangelogUrl = get(
                qualifier = named(name = AppToolkitDiConstants.GITHUB_CHANGELOG),
            ),
            diagnostics = get(),
            dispatchers = get(),
        )
    }

    single<GetChangelogUseCase> {
        GetChangelogUseCase(
            repository = get(),
            buildInfo = get(),
        )
    }

    viewModel {
        ChangelogViewModel(
            getChangelogUseCase = get(),
            telemetryRepository = get(),
        )
    }
}
