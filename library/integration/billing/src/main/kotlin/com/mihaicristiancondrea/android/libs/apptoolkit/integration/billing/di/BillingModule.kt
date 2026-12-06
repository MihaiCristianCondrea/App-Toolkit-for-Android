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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.di

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.remote.BillingRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.remote.DefaultBillingRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.repositories.BillingRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.billing.data.repositories.DefaultBillingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose

/** Owns one Play Billing data source and repository per Koin graph and closes both with the graph. */
val billingModule: Module
    get() = module {
        single<BillingRemoteDataSource> {
            val dispatchers = get<DispatcherProvider>()
            DefaultBillingRemoteDataSource(
                context = androidContext().applicationContext,
                dispatchers = dispatchers,
                diagnostics = get(),
                externalScope = CoroutineScope(context = SupervisorJob() + dispatchers.io),
            )
        } onClose { dataSource -> dataSource?.close() }

        single {
            val dispatchers = get<DispatcherProvider>()
            DefaultBillingRepository(
                remoteDataSource = get(),
                dispatchers = dispatchers,
                diagnostics = get(),
                externalScope = CoroutineScope(context = SupervisorJob() + dispatchers.io),
            )
        } onClose { repository -> repository?.close() } bind BillingRepository::class
    }
