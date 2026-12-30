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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemeMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme.thumbnails.DarkModeThumbnail
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme.thumbnails.LightModeThumbnail
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.theme.thumbnails.SystemModeThumbnail

@Composable
internal fun ThemeModeCard(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title: Int
    val description: Int
    val icon: ImageVector
    when (mode) {
        ThemeMode.LIGHT -> {
            title = R.string.light_mode
            description = R.string.onboarding_theme_light_desc
            icon = Icons.Filled.LightMode
        }

        ThemeMode.DARK -> {
            title = R.string.dark_mode
            description = R.string.onboarding_theme_dark_desc
            icon = Icons.Filled.DarkMode
        }

        ThemeMode.FOLLOW_SYSTEM -> {
            title = R.string.follow_system
            description = R.string.onboarding_theme_system_desc
            icon = Icons.Filled.BrightnessAuto
        }
    }
    ThemeChoicePreviewCard(
        title = stringResource(id = title),
        description = stringResource(id = description),
        icon = icon,
        isSelected = selected,
        onClick = onClick,
        modifier = modifier,
        preview = {
            when (mode) {
                ThemeMode.LIGHT -> LightModeThumbnail(Modifier.fillMaxWidth())
                ThemeMode.DARK -> DarkModeThumbnail(Modifier.fillMaxWidth())
                ThemeMode.FOLLOW_SYSTEM -> SystemModeThumbnail(Modifier.fillMaxWidth())
            }
        },
    )
}
