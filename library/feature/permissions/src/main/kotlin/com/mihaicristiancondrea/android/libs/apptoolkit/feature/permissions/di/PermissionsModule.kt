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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.di

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.local.PermissionCatalogLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.models.PermissionLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.repositories.DefaultPermissionsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.repositories.PermissionsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.PermissionsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Binds the installed manifest catalogue, the state holder for the Permissions page, and the default
 * [PermissionLinks] for hosts to override.
 */
val permissionsModule: Module = module {
    single { PermissionLinks() }
    single { PermissionCatalogLocalDataSource(context = androidContext(), dispatchers = get()) }
    single<PermissionsRepository> { DefaultPermissionsRepository(source = get(), links = get()) }
    viewModelOf(::PermissionsViewModel)
}
