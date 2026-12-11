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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.di

import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.local.AndroidWidgetAppsDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.local.WidgetBitmapBudgetDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.remote.CoilWidgetIconDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.repositories.DefaultWidgetAppsRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.repositories.WidgetAppsRepository
import org.koin.dsl.module

/**
 * The App Icons widget's bindings: its repository and the package and icon sources behind it. The
 * framework-created `AppIconsWidget` resolves the repository from the app's graph.
 */
val appIconsWidgetModule = module {
    single { AndroidWidgetAppsDataSource(context = get(), dispatchers = get()) }
    single { WidgetBitmapBudgetDataSource(context = get()) }
    single { CoilWidgetIconDataSource(context = get(), dispatchers = get()) }
    single<WidgetAppsRepository> {
        DefaultWidgetAppsRepository(
            developerApps = get(),
            local = get(),
            remote = get(),
            installedApps = get(),
            bitmapBudget = get(),
        )
    }
}
