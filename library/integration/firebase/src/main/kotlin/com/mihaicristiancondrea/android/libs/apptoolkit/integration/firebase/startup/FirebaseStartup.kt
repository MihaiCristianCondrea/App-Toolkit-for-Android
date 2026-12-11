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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.startup

import com.google.firebase.analytics.analytics
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.local.SettingsTestLabLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.repositories.FirebaseTelemetryRepository

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.initialize

/** Starts the default Firebase app and configures its Play Integrity App Check provider. */
object FirebaseStartup {
    /**
     * Ensures the default Firebase app is ready, including its Crashlytics handler. On a Test Lab or
     * pre-launch report device it also turns analytics collection off before anything is reported,
     * so a robot run never counts as a user; [FirebaseTelemetryRepository] keeps it off.
     */
    fun initialize(context: Context) {
        Firebase.initialize(context = context)
        if (SettingsTestLabLocalDataSource(context).isTestLabDevice) {
            runCatching { Firebase.analytics.setAnalyticsCollectionEnabled(false) }
        }
    }

    /** Installs App Check after [initialize] and before any App Check protected SDK work. */
    fun installAppCheck() {
        Firebase.appCheck.installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance(),
        )
    }
}
