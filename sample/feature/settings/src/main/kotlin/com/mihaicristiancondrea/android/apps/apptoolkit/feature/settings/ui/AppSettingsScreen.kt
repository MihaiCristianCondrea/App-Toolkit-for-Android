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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.data.constants.SettingsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.ui.styles.AppSettingsPreferenceStyles
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openAppNotificationSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.SettingsScreen

/**
 * The sample's settings screen: the Toolkit's settings list, with the sample's icon and colors for
 * each root row, and the notifications row opening the system's notification settings.
 */
@Composable
fun AppSettingsScreen() {
    val context = LocalContext.current
    SettingsScreen(
        preferenceStyles = AppSettingsPreferenceStyles,
        onAction = { action ->
            when (action) {
                SettingsConstants.ACTION_OPEN_NOTIFICATION_SETTINGS -> context.openAppNotificationSettings()
                else -> false
            }
        },
    )
}
