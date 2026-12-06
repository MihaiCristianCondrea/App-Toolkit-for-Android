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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry

/**
 * Reads the root settings from the host's [localDataSource] and the searchable rows from every
 * registered [searchDataSources]. Rows with the same title and destination appear once, the first
 * data source's.
 */
class DefaultSettingsRepository(
    private val localDataSource: SettingsLocalDataSource,
    private val searchDataSources: List<SettingsSearchDataSource>,
) : SettingsRepository {

    override suspend fun settingsCatalog(): SettingsCatalog = localDataSource.settingsCatalog()

    override fun searchEntries(context: SettingsSearchContext): List<SettingsSearchEntry> =
        searchDataSources
            .flatMap { dataSource -> dataSource.searchEntries(context = context) }
            .distinctBy { entry -> entry.title to entry.destination }
}
