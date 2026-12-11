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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.data.local

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.data.constants.SettingsConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsText
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AboutScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AdvancedSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DisplaySettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.PrivacySettingsScreen
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.R as SettingsR

class AppSettingsLocalDataSourceTest {

    private val dataSource = AppSettingsLocalDataSource()

    @Test
    fun `the catalog lists the sample's rows in two untitled categories`() = runTest {
        val catalog = dataSource.settingsCatalog()

        assertEquals(2, catalog.categories.size)
        assertTrue(catalog.categories.all { it.title == null })
        assertEquals(
            listOf(
                listOf(SettingsConstants.KEY_SETTINGS_NOTIFICATION, SettingsConstants.KEY_SETTINGS_DISPLAY),
                listOf(
                    SettingsConstants.KEY_SETTINGS_SECURITY_AND_PRIVACY,
                    SettingsConstants.KEY_SETTINGS_ADVANCED,
                    SettingsConstants.KEY_SETTINGS_ABOUT,
                ),
            ),
            catalog.categories.map { category -> category.entries.map { it.key } },
        )
    }

    @Test
    fun `each row names its title and summary resources and the Toolkit page it opens`() = runTest {
        val entries = dataSource.settingsCatalog().categories.flatMap { it.entries }

        assertEquals(
            listOf(
                SettingsR.string.notifications,
                SettingsR.string.display,
                SettingsR.string.security_and_privacy,
                SettingsR.string.advanced,
                CoreUiR.string.about,
            ),
            entries.map { (it.title as SettingsText.Resource).id },
        )
        assertEquals(
            listOf(
                SettingsR.string.summary_preference_settings_notifications,
                SettingsR.string.summary_preference_settings_display,
                SettingsR.string.summary_preference_settings_privacy_and_security,
                SettingsR.string.summary_preference_settings_advanced,
                SettingsR.string.summary_preference_settings_about,
            ),
            entries.map { (it.summary as SettingsText.Resource).id },
        )
        assertEquals(
            listOf(PrivacySettingsScreen, DisplaySettingsScreen, PrivacySettingsScreen, AdvancedSettingsScreen, AboutScreen),
            entries.map { it.destination },
        )
    }

    @Test
    fun `only notifications names an action, falling back to the privacy page`() = runTest {
        val entries = dataSource.settingsCatalog().categories.flatMap { it.entries }
        val notifications = entries.first()

        assertEquals(SettingsConstants.ACTION_OPEN_NOTIFICATION_SETTINGS, notifications.action)
        assertEquals(PrivacySettingsScreen, notifications.destination)
        entries.drop(1).forEach { assertNull(it.action) }
    }
}
