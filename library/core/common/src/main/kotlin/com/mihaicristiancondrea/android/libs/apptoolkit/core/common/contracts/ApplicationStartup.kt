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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.contracts

import android.app.Application
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.AppToolkitApplication

/**
 * The integrations an app starts synchronously, in order, when its process starts.
 *
 * [AppToolkitApplication] resolves the optional Koin binding after `super.onCreate()` and calls
 * [initialize] on the main thread before it launches the host's asynchronous setup, so whatever
 * [initialize] starts is ready before any activity is created. `appToolkitModules` binds the
 * Toolkit's sequence; a host with different integrations binds its own after it.
 */
fun interface ApplicationStartup {
    /**
     * Initializes the selected integrations in their required order. It runs once per process, on
     * the main thread, and a failure propagates to the host's `onCreate`.
     */
    fun initialize(application: Application)

    /**
     * Releases integrations [initialize] started. Called from `Application.onTerminate`, which
     * Android calls only in emulated processes, never on a production device, so nothing may rely
     * on it.
     */
    fun onTerminate() {}
}
