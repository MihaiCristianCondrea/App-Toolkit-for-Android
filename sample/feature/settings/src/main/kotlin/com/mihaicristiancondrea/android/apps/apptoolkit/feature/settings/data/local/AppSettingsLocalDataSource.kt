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
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalog
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsCatalogEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsText
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AboutScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.AdvancedSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.DisplaySettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.PrivacySettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.R as SettingsR

/**
 * The sample's root settings: two categories, in display order.
 *
 * Each row names the Toolkit page it opens. The notifications row also names an action, which the
 * settings screen runs first to open the system's notification settings; when that page is
 * missing, the row opens the Toolkit's privacy page instead.
 */
class AppSettingsLocalDataSource : SettingsLocalDataSource {

    override suspend fun settingsCatalog(): SettingsCatalog = SettingsCatalog(
        categories = listOf(
            SettingsCatalogCategory(
                entries = listOf(
                    SettingsCatalogEntry(
                        key = SettingsConstants.KEY_SETTINGS_NOTIFICATION,
                        title = SettingsText.Resource(id = SettingsR.string.notifications),
                        summary = SettingsText.Resource(id = SettingsR.string.summary_preference_settings_notifications),
                        destination = PrivacySettingsScreen,
                        action = SettingsConstants.ACTION_OPEN_NOTIFICATION_SETTINGS,
                    ),
                    SettingsCatalogEntry(
                        key = SettingsConstants.KEY_SETTINGS_DISPLAY,
                        title = SettingsText.Resource(id = SettingsR.string.display),
                        summary = SettingsText.Resource(id = SettingsR.string.summary_preference_settings_display),
                        destination = DisplaySettingsScreen,
                    ),
                ),
            ),
            SettingsCatalogCategory(
                entries = listOf(
                    SettingsCatalogEntry(
                        key = SettingsConstants.KEY_SETTINGS_SECURITY_AND_PRIVACY,
                        title = SettingsText.Resource(id = SettingsR.string.security_and_privacy),
                        summary = SettingsText.Resource(id = SettingsR.string.summary_preference_settings_privacy_and_security),
                        destination = PrivacySettingsScreen,
                    ),
                    SettingsCatalogEntry(
                        key = SettingsConstants.KEY_SETTINGS_ADVANCED,
                        title = SettingsText.Resource(id = SettingsR.string.advanced),
                        summary = SettingsText.Resource(id = SettingsR.string.summary_preference_settings_advanced),
                        destination = AdvancedSettingsScreen,
                    ),
                    SettingsCatalogEntry(
                        key = SettingsConstants.KEY_SETTINGS_ABOUT,
                        title = SettingsText.Resource(id = CoreUiR.string.about),
                        summary = SettingsText.Resource(id = SettingsR.string.summary_preference_settings_about),
                        destination = AboutScreen,
                    ),
                ),
            ),
        ),
    )
}
