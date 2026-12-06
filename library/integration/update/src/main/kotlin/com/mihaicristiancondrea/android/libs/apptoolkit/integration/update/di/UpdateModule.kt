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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.di

import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote.DefaultInAppUpdateRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote.InAppUpdateRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.DefaultInAppUpdateRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.InAppUpdateRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/** Binds the Play in-app update remote data source and repository for consuming features. */
val updateModule: Module
    get() = module {
        single<InAppUpdateRemoteDataSource> { DefaultInAppUpdateRemoteDataSource() }
        single<InAppUpdateRepository> { DefaultInAppUpdateRepository(remoteDataSource = get()) }
    }
