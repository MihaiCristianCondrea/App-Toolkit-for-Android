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
package com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.data.local

import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilities
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.R
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.shellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AdsSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DiagnosticsSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.PermissionsScreen
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class PrivacySettingsSearchDataSourceTest {

    private data object Home : NavKey

    private val graph = shellGraph(appTitle = 0) {
        tab(key = Home, label = 0, icon = IconSource.Vector(imageVector = Icons.Outlined.Home)) {}
    }

    @Test
    fun `each privacy row opens the page the row opens`() {
        fun entry(title: Int, summary: Int, destination: NavKey) =
            SettingsSearchEntry(
                title = title,
                section = R.string.security_and_privacy,
                destination = destination,
                summary = summary,
            )

        assertEquals(
            listOf(
                entry(
                    title = R.string.permissions,
                    summary = R.string.summary_preference_settings_permissions,
                    destination = PermissionsScreen,
                ),
                entry(
                    title = R.string.ads,
                    summary = R.string.summary_preference_settings_ads,
                    destination = AdsSettingsScreen,
                ),
                entry(
                    title = R.string.usage_and_diagnostics,
                    summary = R.string.summary_preference_settings_usage_and_diagnostics,
                    destination = DiagnosticsSettingsScreen,
                ),
            ),
            PrivacySettingsSearchDataSource().searchEntries(context = SettingsSearchContext(capabilities = graph.toShellCapabilities())),
        )
    }
}
