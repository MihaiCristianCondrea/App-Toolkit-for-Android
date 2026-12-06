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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.asStorageFlow
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.constants.ConsentPreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Consent and diagnostics preferences stored in the shared `settings` Preferences DataStore.
 *
 * Implements both contracts because they overlap on the usage-and-diagnostics toggle: the consent
 * feature reads it alongside the ad consents, the diagnostics feature also writes it. A failed
 * read is thrown to the collector as a [StorageException].
 */
class DefaultUsageAndDiagnosticsPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : UsageAndDiagnosticsPreferencesDataSource {

    private val preferencesFlow: Flow<Preferences> = dataStore.data.asStorageFlow()

    override fun settings(default: Boolean): Flow<ConsentSettings> = preferencesFlow.map { preferences ->
        ConsentSettings(
            usageAndDiagnostics = preferences[ConsentPreferenceKeys.usageAndDiagnostics] ?: default,
            analyticsConsent = preferences[ConsentPreferenceKeys.analyticsConsent] ?: default,
            adStorageConsent = preferences[ConsentPreferenceKeys.adStorageConsent] ?: default,
            adUserDataConsent = preferences[ConsentPreferenceKeys.adUserDataConsent] ?: default,
            adPersonalizationConsent = preferences[ConsentPreferenceKeys.adPersonalizationConsent] ?: default,
        )
    }.distinctUntilChanged()

    private fun booleanFlow(key: Preferences.Key<Boolean>, default: Boolean): Flow<Boolean> =
        preferencesFlow.map { preferences: Preferences ->
            preferences[key] ?: default
        }.distinctUntilChanged()

    private suspend fun save(key: Preferences.Key<Boolean>, value: Boolean) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[key] = value
        }
    }

    override fun usageAndDiagnostics(default: Boolean): Flow<Boolean> =
        booleanFlow(key = ConsentPreferenceKeys.usageAndDiagnostics, default = default)

    override suspend fun saveUsageAndDiagnostics(isChecked: Boolean) =
        save(key = ConsentPreferenceKeys.usageAndDiagnostics, value = isChecked)

    override fun analyticsConsent(default: Boolean): Flow<Boolean> =
        booleanFlow(key = ConsentPreferenceKeys.analyticsConsent, default = default)

    override suspend fun saveAnalyticsConsent(isGranted: Boolean) =
        save(key = ConsentPreferenceKeys.analyticsConsent, value = isGranted)

    override fun adStorageConsent(default: Boolean): Flow<Boolean> =
        booleanFlow(key = ConsentPreferenceKeys.adStorageConsent, default = default)

    override suspend fun saveAdStorageConsent(isGranted: Boolean) =
        save(key = ConsentPreferenceKeys.adStorageConsent, value = isGranted)

    override fun adUserDataConsent(default: Boolean): Flow<Boolean> =
        booleanFlow(key = ConsentPreferenceKeys.adUserDataConsent, default = default)

    override suspend fun saveAdUserDataConsent(isGranted: Boolean) =
        save(key = ConsentPreferenceKeys.adUserDataConsent, value = isGranted)

    override fun adPersonalizationConsent(default: Boolean): Flow<Boolean> =
        booleanFlow(key = ConsentPreferenceKeys.adPersonalizationConsent, default = default)

    override suspend fun saveAdPersonalizationConsent(isGranted: Boolean) =
        save(key = ConsentPreferenceKeys.adPersonalizationConsent, value = isGranted)

    override suspend fun saveAll(
        usageAndDiagnostics: Boolean,
        analyticsConsent: Boolean,
        adStorageConsent: Boolean,
        adUserDataConsent: Boolean,
        adPersonalizationConsent: Boolean,
    ) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[ConsentPreferenceKeys.usageAndDiagnostics] = usageAndDiagnostics
            preferences[ConsentPreferenceKeys.analyticsConsent] = analyticsConsent
            preferences[ConsentPreferenceKeys.adStorageConsent] = adStorageConsent
            preferences[ConsentPreferenceKeys.adUserDataConsent] = adUserDataConsent
            preferences[ConsentPreferenceKeys.adPersonalizationConsent] = adPersonalizationConsent
        }
    }
}
