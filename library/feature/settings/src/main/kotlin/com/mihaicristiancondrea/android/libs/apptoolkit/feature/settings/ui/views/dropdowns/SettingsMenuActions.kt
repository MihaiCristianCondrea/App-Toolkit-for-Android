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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.views.dropdowns

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dropdowns.CommonDropdownMenuItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dropdowns.MoreOptionsMenu
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.HelpScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR

/**
 * Top-app-bar actions for the settings root.
 *
 * Help belongs to the screen the settings tree starts at, not to each page inside it, so only the
 * settings list's app bar carries it; `settingsScreen()` puts it there. It opens [HelpScreen].
 */
@Composable
fun SettingsMenuActions(
    style: GeneralButtonStyle = GeneralButtonStyle.Text,
) {
    val navigator = LocalShellNavigator.current

    MoreOptionsMenu(style = style) { close ->
        CommonDropdownMenuItem(
            textResId = NavigationR.string.help_and_feedback,
            icon = Icons.AutoMirrored.Outlined.HelpOutline,
            onClick = {
                close()
                navigator.navigate(key = HelpScreen)
            },
        )
    }
}
