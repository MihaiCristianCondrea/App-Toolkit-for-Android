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
package com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.data.local

import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilities
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.R
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.shellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AboutScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.LicensesScreen
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

class AboutSettingsSearchDataSourceTest {

    private data object Home : NavKey

    private val graph =
        shellGraph(appTitle = 0) { tab(Home, 0, IconSource.Vector(Icons.Outlined.Home)) {} }

    @Test
    fun `the About rows open About, and the licenses row the licenses page`() {
        assertEquals(
            listOf(
                SettingsSearchEntry(
                    title = R.string.app_info,
                    section = CoreUiR.string.about,
                    destination = AboutScreen
                ),
                SettingsSearchEntry(
                    title = R.string.device_info,
                    section = CoreUiR.string.about,
                    destination = AboutScreen
                ),
                SettingsSearchEntry(
                    title = R.string.oss_license_title,
                    section = CoreUiR.string.about,
                    destination = LicensesScreen,
                    summary = R.string.summary_preference_settings_oss,
                ),
            ),
            AboutSettingsSearchDataSource().searchEntries(SettingsSearchContext(graph.toShellCapabilities())),
        )
    }
}
