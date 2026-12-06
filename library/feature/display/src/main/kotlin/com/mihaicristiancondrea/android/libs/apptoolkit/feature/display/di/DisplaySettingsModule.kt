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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.di

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.DisplaySettingsViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.StartupDestinations
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.data.local.DisplaySettingsSearchDataSource
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Registers the display settings search data source and ViewModel for the host. */
val displaySettingsModule: Module = module {
    single<SettingsSearchDataSource>(qualifier = named(name = "display")) {
        DisplaySettingsSearchDataSource(
            startupDestinationCount = getOrNull<StartupDestinations>()?.destinations?.size ?: 0,
        )
    }
    viewModel {
        DisplaySettingsViewModel(
            displayPreferences = get(),
            themePreferences = get(),
            telemetryRepository = get(),
        )
    }
}
