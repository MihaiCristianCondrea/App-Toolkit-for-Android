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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.asStorageFlow
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.constants.OnboardingPreferenceKeys
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * First-run state stored in the shared `settings` Preferences DataStore. A failed read is thrown
 * to the collector as a [StorageException].
 */
class DefaultOnboardingPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : OnboardingPreferencesDataSource {

    override val startup: Flow<Boolean> = dataStore.data
        .asStorageFlow()
        .map { preferences: Preferences ->
            preferences[OnboardingPreferenceKeys.startup] != false
        }
        .distinctUntilChanged()

    override suspend fun saveStartup(isFirstTime: Boolean) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[OnboardingPreferenceKeys.startup] = isFirstTime
        }
    }
}
