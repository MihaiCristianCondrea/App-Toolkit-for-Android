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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.di

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.data.local.DefaultFavoritesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.data.local.FavoritesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.data.repositories.DefaultFavoritesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.data.repositories.FavoritesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.MoreAppsViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.di.constants.DataStoreQualifiers
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

val appsModule: Module = module {
    viewModel {
        MoreAppsViewModel(
            developerAppsRepository = get(),
            installedAppsRepository = get(),
            favoritesRepository = get(),
            telemetryRepository = get(),
        )
    }

    single<FavoritesPreferencesDataSource> { DefaultFavoritesPreferencesDataSource(dataStore = get(qualifier = named(DataStoreQualifiers.SETTINGS))) }
    single<FavoritesRepository> {
        DefaultFavoritesRepository(
            preferences = get(),
            diagnostics = get()
        )
    }
}
