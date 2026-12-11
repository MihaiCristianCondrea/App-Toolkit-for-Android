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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.data.local

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.advanced.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AdvancedSettingsScreen

/**
 * The advanced page's rows the settings search finds. The bug report shows only where an issue
 * reporter is bound, and the developer options only once unlocked, so neither is listed.
 */
internal class AdvancedSettingsSearchDataSource : SettingsSearchDataSource {

    override fun searchEntries(context: SettingsSearchContext): List<SettingsSearchEntry> = listOf(
        SettingsSearchEntry(
            title = R.string.storage_and_cache,
            section = R.string.advanced,
            destination = AdvancedSettingsScreen,
            summary = R.string.summary_preference_settings_storage,
        ),
    )
}
