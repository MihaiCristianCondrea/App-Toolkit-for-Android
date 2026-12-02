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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.domain.models.ThemeMode

/**
 * Whether the app draws in its dark theme for [themeMode]: the person's explicit choice, or the
 * system setting when they follow it.
 *
 * Battery saver does not override an explicit choice. On Android 10 and later the system switches
 * its own dark theme on in battery saver, so "follow system" already goes dark there; someone who
 * picked Light gets light.
 */
@Composable
fun isAppInDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.FOLLOW_SYSTEM -> isSystemInDarkTheme()
}
