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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.data.local

import android.os.Build
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.data.transformers.displayRows
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DisplaySettingsScreen

/**
 * The display settings rows the settings search finds: exactly the rows the page shows in this
 * app, from the same `displayRows`.
 *
 * @param startupDestinationCount How many places the host can open on; none when it binds none.
 * @param sdkInt The Android version the rows are for, the device's by default.
 */
internal class DisplaySettingsSearchDataSource(
    private val startupDestinationCount: Int,
    private val sdkInt: Int = Build.VERSION.SDK_INT,
) : SettingsSearchDataSource {

    override fun searchEntries(context: SettingsSearchContext): List<SettingsSearchEntry> =
        displayRows(
            capabilities = context.capabilities,
            startupDestinationCount = startupDestinationCount,
            sdkInt = sdkInt,
        ).map { row ->
            SettingsSearchEntry(
                title = row.title,
                section = R.string.display,
                destination = DisplaySettingsScreen,
                summary = row.summary,
            )
        }
}
