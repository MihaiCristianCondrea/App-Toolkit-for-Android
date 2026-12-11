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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.di

import com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.local.SettingsTestLabLocalDataSource
import org.koin.android.ext.koin.androidContext

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.AnalyticsObserver
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.ObservedTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.TelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.repositories.FirebaseTelemetryRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Koin module for the firebase integration.
 */
val firebaseModule: Module = module {
    // Every event also reaches the app's on-device AnalyticsObservers, whatever the consent.
    single<TelemetryRepository> {
        val scope = this
        ObservedTelemetryRepository(
            delegate = FirebaseTelemetryRepository(testLab = SettingsTestLabLocalDataSource(androidContext())),
            observers = { scope.getAll<AnalyticsObserver>() },
        )
    }
}
