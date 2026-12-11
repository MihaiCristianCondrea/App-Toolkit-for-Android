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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dropdowns.CommonDropdownMenuItem
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.HelpScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR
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
    val showMenu = rememberSaveable { mutableStateOf(value = false) }
    val rotation by animateFloatAsState(
        targetValue = if (showMenu.value) 90f else 0f,
        label = "SettingsMenuRotation",
    )

    AnimatedIconButtonDirection(
        modifier = Modifier.graphicsLayer { rotationZ = rotation },
        fromRight = true,
        contentDescription = stringResource(id = CoreUiR.string.content_description_more_options),
        icon = IconSource.Vector(imageVector = Icons.Rounded.MoreVert),
        style = style,
        containerColor = if (style == GeneralButtonStyle.Tonal) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            null
        },
        onClick = { showMenu.value = true },
    )

    DropdownMenu(
        expanded = showMenu.value,
        shape = MaterialTheme.shapes.largeIncreased,
        onDismissRequest = { showMenu.value = false },
    ) {
        CommonDropdownMenuItem(
            textResId = NavigationR.string.help_and_feedback,
            icon = Icons.AutoMirrored.Outlined.HelpOutline,
            onClick = {
                showMenu.value = false
                navigator.navigate(key = HelpScreen)
            },
        )
    }
}
