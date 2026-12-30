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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.di

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.data.local.ThemeSettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.ThemeSettingsViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.SeasonalThemeOverlayViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.effects.SeasonalThemeInstaller
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Binds the theme settings search data source, [ThemeSettingsViewModel], [SeasonalThemeOverlayViewModel],
 * [SeasonalThemeInstaller].
 */
val themeSettingsModule: Module = module {
    single<SettingsSearchDataSource>(qualifier = named(name = "theme")) { ThemeSettingsSearchDataSource() }
    viewModel {
        ThemeSettingsViewModel(preferences = get(), seasonal = get(), telemetryRepository = get())
    }
    viewModel {
        SeasonalThemeOverlayViewModel(seasonal = get(), theme = get(), telemetryRepository = get())
    }
    single<SeasonalThemeInstaller> { SeasonalThemeInstaller(application = androidApplication()) }
}
