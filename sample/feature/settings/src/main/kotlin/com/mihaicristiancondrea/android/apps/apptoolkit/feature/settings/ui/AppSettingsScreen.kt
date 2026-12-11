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

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.settings.data.constants.SettingsConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openAppNotificationSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.SettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreferenceStyle

/**
 * The sample's settings screen: the Toolkit's settings list, with the sample's icon and colors for
 * each root row, and the notifications row opening the system's notification settings.
 */
@Composable
fun AppSettingsScreen() {
    val context = LocalContext.current
    SettingsScreen(
        preferenceStyles = AppSettingsStyles,
        onAction = { action ->
            when (action) {
                SettingsConstants.ACTION_OPEN_NOTIFICATION_SETTINGS -> context.openAppNotificationSettings()
                else -> false
            }
        },
    )
}

private val AppSettingsStyles: Map<String, SettingsPreferenceStyle> = mapOf(
    SettingsConstants.KEY_SETTINGS_NOTIFICATION to style(
        icon = Icons.Outlined.Notifications,
        iconColor = 0xFF8D0154,
        containerColor = 0xFFFFD8EF,
    ),
    SettingsConstants.KEY_SETTINGS_DISPLAY to style(
        icon = Icons.Outlined.Palette,
        iconColor = 0xFF763504,
        containerColor = 0xFFFFDCC3,
    ),
    SettingsConstants.KEY_SETTINGS_SECURITY_AND_PRIVACY to style(
        icon = Icons.Outlined.Security,
        iconColor = 0xFF014E69,
        containerColor = 0xFFBDE9FF,
    ),
    SettingsConstants.KEY_SETTINGS_ADVANCED to style(
        icon = Icons.Outlined.Build,
        iconColor = 0xFF572AA4,
        containerColor = 0xFFEEDCFE,
    ),
    SettingsConstants.KEY_SETTINGS_ABOUT to style(
        icon = Icons.Outlined.Info,
        iconColor = 0xFF484848,
        containerColor = 0xFFE3E3E3,
    ),
)

private fun style(
    icon: ImageVector,
    iconColor: Long,
    containerColor: Long,
) = SettingsPreferenceStyle(
    icon = IconSource.Vector(imageVector = icon),
    useIconContainer = true,
    iconColor = Color(color = iconColor),
    iconContainerColor = Color(color = containerColor),
)
