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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.constants.SeasonalPreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.constants.ThemePreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.WeatherEffect
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.HolidaySeason
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.StaticPaletteIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.transformers.sanitizeStaticPaletteId
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.models.HolidayThemePreferences
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.models.HolidayThemeSnapshot
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.mappers.toPreferenceValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.mappers.toStorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.mappers.toThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Seasonal preferences in the shared `settings` DataStore. Unknown weather-effect names use
 * [WeatherEffect.Automatic]; unknown season names produce no holiday snapshot. Snapshot fields
 * are written or cleared in one transaction.
 */
class DefaultSeasonalThemePreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : SeasonalThemePreferencesDataSource {

    private val preferencesFlow = dataStore.data.catch { error ->
        throw error.toStorageException() ?: error
    }

    override val seasonalThemesUnlocked: Flow<Boolean> = preferencesFlow.map { preferences ->
        preferences[SeasonalPreferenceKeys.unlocked] == true
    }.distinctUntilChanged()

    override val weatherEffect: Flow<WeatherEffect> = preferencesFlow.map { preferences ->
        preferences[SeasonalPreferenceKeys.weatherEffect]
            ?.let { name -> WeatherEffect.entries.firstOrNull { it.name == name } }
            ?: WeatherEffect.Automatic
    }.distinctUntilChanged()

    override val lastHolidayGreeting: Flow<String?> = preferencesFlow.map { preferences ->
        preferences[SeasonalPreferenceKeys.lastHolidayGreeting]
    }.distinctUntilChanged()

    override val holidayThemeSnapshot: Flow<HolidayThemeSnapshot?> =
        preferencesFlow.map { it.readHolidaySnapshot() }.distinctUntilChanged()

    override suspend fun saveSeasonalThemesUnlocked(unlocked: Boolean) {
        dataStore.edit { preferences: MutablePreferences -> preferences[SeasonalPreferenceKeys.unlocked] = unlocked }
    }

    override suspend fun unlockSeasonalThemes(): Boolean {
        var changed = false
        dataStore.edit { preferences ->
            if (preferences[SeasonalPreferenceKeys.unlocked] != true) {
                preferences[SeasonalPreferenceKeys.unlocked] = true
                changed = true
            }
        }
        return changed
    }

    override suspend fun saveWeatherEffect(effect: WeatherEffect) {
        dataStore.edit { preferences: MutablePreferences -> preferences[SeasonalPreferenceKeys.weatherEffect] = effect.name }
    }

    override suspend fun saveLastHolidayGreeting(occurrenceKey: String) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[SeasonalPreferenceKeys.lastHolidayGreeting] = occurrenceKey
        }
    }

    override suspend fun saveHolidayThemeSnapshot(snapshot: HolidayThemeSnapshot?) {
        dataStore.edit { preferences -> preferences.writeHolidaySnapshot(snapshot, preferences.storedThemeModes()) }
    }

    override suspend fun updateHolidayTheme(transform: (HolidayThemePreferences) -> HolidayThemePreferences) {
        dataStore.edit { preferences ->
            val storedModes = preferences.storedThemeModes()
            val current = HolidayThemePreferences(
                paletteId = sanitizeStaticPaletteId(id = preferences[ThemePreferenceKeys.staticPaletteId] ?: StaticPaletteIds.DEFAULT),
                dynamicColors = preferences[ThemePreferenceKeys.dynamicColors] != false,
                snapshot = preferences.readHolidaySnapshot(),
                themeMode = preferences[ThemePreferenceKeys.themeMode].toThemeMode(),
            )
            val next = transform(current)
            if (next.paletteId != current.paletteId) {
                preferences[ThemePreferenceKeys.staticPaletteId] = sanitizeStaticPaletteId(id = next.paletteId)
            }
            if (next.dynamicColors != current.dynamicColors) {
                preferences[ThemePreferenceKeys.dynamicColors] = next.dynamicColors
            }
            if (next.themeMode != current.themeMode) {
                preferences[ThemePreferenceKeys.themeMode] = next.themeMode.toStoredValue(storedModes)
            }
            if (next.snapshot != current.snapshot) preferences.writeHolidaySnapshot(next.snapshot, storedModes)
        }
    }

    private fun Preferences.readHolidaySnapshot(): HolidayThemeSnapshot? {
        val season = this[SeasonalPreferenceKeys.holidaySeason]
            ?.let { name -> HolidaySeason.entries.firstOrNull { it.name == name } }
            ?: return null
        return HolidayThemeSnapshot(
            season = season,
            previousPaletteId = sanitizeStaticPaletteId(id = this[SeasonalPreferenceKeys.previousPaletteId] ?: StaticPaletteIds.DEFAULT),
            previousDynamicColors = this[SeasonalPreferenceKeys.previousDynamicColors] != false,
            previousThemeMode = this[SeasonalPreferenceKeys.previousThemeMode]?.toThemeMode(),
        )
    }

    /** The theme mode values as stored, before decoding, in the order [toStoredValue] prefers them. */
    private fun Preferences.storedThemeModes(): List<String> = listOfNotNull(
        this[SeasonalPreferenceKeys.previousThemeMode],
        this[ThemePreferenceKeys.themeMode],
    )

    /**
     * Encodes this mode, keeping a stored value that already decodes to it. A value this version
     * does not recognize, such as one written by a newer version, decodes to
     * [ThemeMode.FOLLOW_SYSTEM]; a holiday must put it back as it was rather than rewrite it.
     */
    private fun ThemeMode.toStoredValue(storedModes: List<String>): String =
        storedModes.firstOrNull { stored -> stored.toThemeMode() == this } ?: toPreferenceValue()

    private fun MutablePreferences.writeHolidaySnapshot(
        snapshot: HolidayThemeSnapshot?,
        storedModes: List<String>,
    ) {
        if (snapshot == null) {
            remove(SeasonalPreferenceKeys.holidaySeason)
            remove(SeasonalPreferenceKeys.previousPaletteId)
            remove(SeasonalPreferenceKeys.previousDynamicColors)
            remove(SeasonalPreferenceKeys.previousThemeMode)
        } else {
            this[SeasonalPreferenceKeys.holidaySeason] = snapshot.season.name
            this[SeasonalPreferenceKeys.previousPaletteId] = snapshot.previousPaletteId
            this[SeasonalPreferenceKeys.previousDynamicColors] = snapshot.previousDynamicColors
            val previousThemeMode = snapshot.previousThemeMode
            if (previousThemeMode != null) {
                this[SeasonalPreferenceKeys.previousThemeMode] = previousThemeMode.toStoredValue(storedModes)
            } else {
                remove(SeasonalPreferenceKeys.previousThemeMode)
            }
        }
    }
}
