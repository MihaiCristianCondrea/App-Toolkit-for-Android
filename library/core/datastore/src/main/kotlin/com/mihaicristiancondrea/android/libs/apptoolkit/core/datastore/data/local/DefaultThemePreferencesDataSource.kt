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
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.domain.models.ThemePreferencesState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.constants.colorscheme.DynamicPaletteVariant
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.constants.colorscheme.StaticPaletteIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.DataStoreNamesConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.domain.models.ThemeMode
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

    private val themeModeKey =
        stringPreferencesKey(name = DataStoreNamesConstants.DATA_STORE_THEME_MODE)
    private val amoledModeKey =
        booleanPreferencesKey(name = DataStoreNamesConstants.DATA_STORE_AMOLED_MODE)
    private val dynamicColorsKey = ThemePreferenceKeys.dynamicColors
    private val dynamicPaletteVariantKey =
        intPreferencesKey(name = DataStoreNamesConstants.DATA_STORE_DYNAMIC_PALETTE_VARIANT)
    private val staticPaletteIdKey = ThemePreferenceKeys.staticPaletteId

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

    private fun Preferences.themeMode(): ThemeMode = this[themeModeKey].toThemeMode()

    private fun Preferences.amoledMode(): Boolean = this[amoledModeKey] == true

    private fun Preferences.dynamicColors(): Boolean = this[dynamicColorsKey] != false

    private fun Preferences.dynamicPaletteVariant(): Int =
        DynamicPaletteVariant.clamp(this[dynamicPaletteVariantKey] ?: 0)

    private fun Preferences.staticPaletteId(): String =
        StaticPaletteIds.sanitize(this[staticPaletteIdKey] ?: StaticPaletteIds.DEFAULT)

    override suspend fun saveThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[themeModeKey] = mode.toPreferenceValue()
        }
    }

    override suspend fun saveAmoledMode(isChecked: Boolean) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[amoledModeKey] = isChecked
        }
    }

    override suspend fun saveDynamicColors(isChecked: Boolean) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[dynamicColorsKey] = isChecked
        }
    }

    override suspend fun saveDynamicPaletteVariant(variant: Int) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[dynamicPaletteVariantKey] = DynamicPaletteVariant.clamp(variant)
        }
    }

    override suspend fun saveStaticPaletteId(id: String) {
        val safe = StaticPaletteIds.sanitize(id)
        dataStore.edit { preferences: MutablePreferences ->
            preferences[staticPaletteIdKey] = safe
        }
    }

    override suspend fun savePalette(
        dynamicColors: Boolean,
        dynamicPaletteVariant: Int?,
        staticPaletteId: String?,
    ) {
        val safePaletteId: String? = staticPaletteId?.let(StaticPaletteIds::sanitize)
        dataStore.edit { preferences: MutablePreferences ->
            preferences[dynamicColorsKey] = dynamicColors
            dynamicPaletteVariant?.let { variant ->
                preferences[dynamicPaletteVariantKey] = DynamicPaletteVariant.clamp(variant)
            }
            safePaletteId?.let { id -> preferences[staticPaletteIdKey] = id }
        }
    }
}
