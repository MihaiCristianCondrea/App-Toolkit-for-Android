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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.di

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.local.PackageManagerPermissionStatusDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.local.PermissionStatusDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.StartupPermissions
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.repositories.DefaultStartupPermissionsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.repositories.StartupPermissionsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.StartupViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Binds the startup ViewModel, the permission check behind it, and an empty [StartupPermissions]
 * configuration for hosts to override. A host can also replace [PermissionStatusDataSource].
 */
val startupModule: Module = module {
    single { StartupPermissions() }
    single<PermissionStatusDataSource> {
        PackageManagerPermissionStatusDataSource(context = androidContext(), dispatchers = get())
    }
    single<StartupPermissionsRepository> {
        DefaultStartupPermissionsRepository(configuration = get(), dataSource = get())
    }

    viewModel {
        StartupViewModel(
            consentRepository = get(),
            startupPermissionsRepository = get(),
            telemetryRepository = get(),
        )
    }
}
