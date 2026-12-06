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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.di

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.repositories.AboutRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.repositories.DefaultAboutRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.AboutViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.formatters.formatAboutDeviceReport
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.models.AboutDeviceReport
import org.koin.android.ext.koin.androidContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.local.AboutSettingsSearchDataSource
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Qualifier for a host's `(AboutDeviceReport) -> String` formatting override. */
val aboutDeviceReportQualifier = named(name = "aboutDeviceReport")

/** Registers the About repository, device report formatter, ViewModel and search data source. */
val aboutModule: Module = module {
    single<SettingsSearchDataSource>(qualifier = named(name = "about")) { AboutSettingsSearchDataSource() }

    single<(AboutDeviceReport) -> String>(qualifier = aboutDeviceReportQualifier) {
        val context = androidContext()
        val format: (AboutDeviceReport) -> String = { report: AboutDeviceReport -> formatAboutDeviceReport(context = context, report = report) }
        format
    }

    single<AboutRepository> {
        DefaultAboutRepository(
            deviceInfoRepository = get(),
            buildInfo = get(),
            diagnostics = get(),
            googlePlayServices = get(),
        )
    }

    viewModel {
        AboutViewModel(
            aboutRepository = get(),
            clipboard = get(),
            telemetryRepository = get(),
            seasonalThemes = get(),
            formatDeviceReport = get(qualifier = aboutDeviceReportQualifier),
        )
    }
}
