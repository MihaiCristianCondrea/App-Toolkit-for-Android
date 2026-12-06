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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.di

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.repositories.DefaultSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.repositories.SettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.SettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Binds [SettingsRepository] and [SettingsViewModel].
 *
 * The repository reads the host's [SettingsLocalDataSource], which each app binds, and every
 * [SettingsSearchDataSource] bound under a name of its own, such as `named("privacy")`.
 */
val settingsModule: Module = module {
    single<SettingsRepository> {
        DefaultSettingsRepository(
            localDataSource = get(),
            searchDataSources = getAll(),
        )
    }
    viewModel {
        SettingsViewModel(
            settingsRepository = get(),
            telemetryRepository = get(),
            savedStateHandle = get(),
        )
    }
}
