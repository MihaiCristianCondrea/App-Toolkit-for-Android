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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.constants.ThemePreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemePreferencesState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.StaticPaletteIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.transformers.clampDynamicPaletteVariant
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.transformers.sanitizeStaticPaletteId
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.mappers.toPreferenceValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.mappers.toThemeMode
import kotlinx.coroutines.flow.Flow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.mappers.toStorageException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Appearance preferences stored in the shared `settings` Preferences DataStore. A failed read is
 * thrown to the collector as a [StorageException].
 */
class DefaultThemePreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : ThemePreferencesDataSource {

    private val preferencesFlow: Flow<Preferences> = dataStore.data.catch { error ->
        throw error.toStorageException() ?: error
    }

    override val themeMode: Flow<ThemeMode> =
        preferencesFlow.map { preferences: Preferences -> preferences.themeMode() }.distinctUntilChanged()

    override val amoledMode: Flow<Boolean> =
        preferencesFlow.map { preferences: Preferences -> preferences.amoledMode() }.distinctUntilChanged()

    override val dynamicColors: Flow<Boolean> =
        preferencesFlow.map { preferences: Preferences -> preferences.dynamicColors() }.distinctUntilChanged()

    override val dynamicPaletteVariant: Flow<Int> =
        preferencesFlow.map { preferences: Preferences -> preferences.dynamicPaletteVariant() }
            .distinctUntilChanged()

    override val staticPaletteId: Flow<String> =
        preferencesFlow.map { preferences: Preferences -> preferences.staticPaletteId() }
            .distinctUntilChanged()

    override val storedPreferences: Flow<ThemePreferencesState> =
        preferencesFlow.map { preferences: Preferences ->
            ThemePreferencesState(
                themeMode = preferences.themeMode(),
                dynamicColors = preferences.dynamicColors(),
                amoledMode = preferences.amoledMode(),
                dynamicPaletteVariant = preferences.dynamicPaletteVariant(),
                staticPaletteId = preferences.staticPaletteId(),
            )
        }.distinctUntilChanged()

    private fun Preferences.themeMode(): ThemeMode = this[ThemePreferenceKeys.themeMode].toThemeMode()

    private fun Preferences.amoledMode(): Boolean = this[ThemePreferenceKeys.amoledMode] == true

    private fun Preferences.dynamicColors(): Boolean = this[ThemePreferenceKeys.dynamicColors] != false

    private fun Preferences.dynamicPaletteVariant(): Int =
        clampDynamicPaletteVariant(variant = this[ThemePreferenceKeys.dynamicPaletteVariant] ?: 0)

    private fun Preferences.staticPaletteId(): String =
        sanitizeStaticPaletteId(id = this[ThemePreferenceKeys.staticPaletteId] ?: StaticPaletteIds.DEFAULT)

    override suspend fun saveThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[ThemePreferenceKeys.themeMode] = mode.toPreferenceValue()
        }
    }

    override suspend fun saveAmoledMode(isChecked: Boolean) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[ThemePreferenceKeys.amoledMode] = isChecked
        }
    }

    override suspend fun saveDynamicColors(isChecked: Boolean) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[ThemePreferenceKeys.dynamicColors] = isChecked
        }
    }

    override suspend fun saveDynamicPaletteVariant(variant: Int) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[ThemePreferenceKeys.dynamicPaletteVariant] = clampDynamicPaletteVariant(variant = variant)
        }
    }

    override suspend fun saveStaticPaletteId(id: String) {
        val safe = sanitizeStaticPaletteId(id = id)
        dataStore.edit { preferences: MutablePreferences ->
            preferences[ThemePreferenceKeys.staticPaletteId] = safe
        }
    }

    override suspend fun savePalette(
        dynamicColors: Boolean,
        dynamicPaletteVariant: Int?,
        staticPaletteId: String?,
    ) {
        val safePaletteId: String? = staticPaletteId?.let(::sanitizeStaticPaletteId)
        dataStore.edit { preferences: MutablePreferences ->
            preferences[ThemePreferenceKeys.dynamicColors] = dynamicColors
            dynamicPaletteVariant?.let { variant ->
                preferences[ThemePreferenceKeys.dynamicPaletteVariant] = clampDynamicPaletteVariant(variant = variant)
            }
            safePaletteId?.let { id -> preferences[ThemePreferenceKeys.staticPaletteId] = id }
        }
    }
}
