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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.RulerConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTilesPreferenceKeys
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerSettings
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.asStorageFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Stores Toolkit Tiles catalogue preferences in the app's shared Preferences DataStore. A failed
 * read is thrown to the collector as a [StorageException].
 */
class DefaultToolkitTilesPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : ToolkitTilesPreferencesDataSource {

    private val preferencesFlow: Flow<Preferences> = dataStore.data.asStorageFlow()

    override val expandedCategoryIds: Flow<Set<String>?> = preferencesFlow.map { preferences ->
        preferences[ToolkitTilesPreferenceKeys.EXPANDED_CATEGORY_IDS]
    }

    override suspend fun saveExpandedCategoryIds(categoryIds: Set<String>) {
        dataStore.edit { preferences ->
            preferences[ToolkitTilesPreferenceKeys.EXPANDED_CATEGORY_IDS] = categoryIds
        }
    }

    override val counterValue: Flow<Int> = preferencesFlow.map { preferences ->
        preferences[ToolkitTilesPreferenceKeys.COUNTER_VALUE] ?: 0
    }.distinctUntilChanged()

    override suspend fun incrementCounter() {
        dataStore.edit { preferences ->
            preferences[ToolkitTilesPreferenceKeys.COUNTER_VALUE] = (preferences[ToolkitTilesPreferenceKeys.COUNTER_VALUE] ?: 0) + 1
        }
    }

    override suspend fun decrementCounter() {
        dataStore.edit { preferences ->
            preferences[ToolkitTilesPreferenceKeys.COUNTER_VALUE] = (preferences[ToolkitTilesPreferenceKeys.COUNTER_VALUE] ?: 0).coerceAtLeast(1) - 1
        }
    }

    override val rulerScale: Flow<Float> = preferencesFlow.map { preferences ->
        preferences[ToolkitTilesPreferenceKeys.RULER_SCALE]?.takeIf { it.isFinite() && it in 0.5f..2f } ?: 1f
    }.distinctUntilChanged()

    override suspend fun saveRulerScale(scale: Float) {
        require(scale.isFinite() && scale in 0.5f..2f)
        dataStore.edit { it[ToolkitTilesPreferenceKeys.RULER_SCALE] = scale }
    }

    override val rulerSettings: Flow<RulerSettings> = preferencesFlow.map { preferences ->
        val defaults = RulerSettings()
        RulerSettings(
            units = RulerUnits.entries.firstOrNull { it.name == preferences[ToolkitTilesPreferenceKeys.RULER_UNITS] } ?: defaults.units,
            edge = RulerEdge.entries.firstOrNull { it.name == preferences[ToolkitTilesPreferenceKeys.RULER_EDGE] } ?: defaults.edge,
            countFromEnd = preferences[ToolkitTilesPreferenceKeys.RULER_COUNT_FROM_END] ?: defaults.countFromEnd,
            inchDivisions = preferences[ToolkitTilesPreferenceKeys.RULER_INCH_DIVISIONS]?.takeIf { it in RulerConstants.INCH_DIVISIONS } ?: defaults.inchDivisions,
            synced = preferences[ToolkitTilesPreferenceKeys.RULER_SYNCED] ?: defaults.synced,
            advanced = preferences[ToolkitTilesPreferenceKeys.RULER_ADVANCED] ?: defaults.advanced,
        )
    }.distinctUntilChanged()

    override suspend fun saveRulerSettings(settings: RulerSettings) {
        require(settings.inchDivisions in RulerConstants.INCH_DIVISIONS)
        dataStore.edit { preferences ->
            preferences[ToolkitTilesPreferenceKeys.RULER_UNITS] = settings.units.name
            preferences[ToolkitTilesPreferenceKeys.RULER_EDGE] = settings.edge.name
            preferences[ToolkitTilesPreferenceKeys.RULER_COUNT_FROM_END] = settings.countFromEnd
            preferences[ToolkitTilesPreferenceKeys.RULER_INCH_DIVISIONS] = settings.inchDivisions
            preferences[ToolkitTilesPreferenceKeys.RULER_SYNCED] = settings.synced
            preferences[ToolkitTilesPreferenceKeys.RULER_ADVANCED] = settings.advanced
        }
    }

    override suspend fun resetCounter() {
        dataStore.edit { preferences -> preferences.remove(ToolkitTilesPreferenceKeys.COUNTER_VALUE) }
    }
}
