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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.contracts

/** Interactions from the theme settings page. */
internal sealed interface ThemeSettingsAction {
    data object Retry : ThemeSettingsAction
    data class SelectPaletteTab(val page: Int) : ThemeSettingsAction
    data class SelectDynamicPalette(val variant: Int) : ThemeSettingsAction
    data class SelectStaticPalette(val id: String, val seasonal: Boolean) : ThemeSettingsAction
    data class SelectThemeMode(val mode: String) : ThemeSettingsAction
    data class SetAmoledMode(val enabled: Boolean) : ThemeSettingsAction
    data object OpenDisplaySettings : ThemeSettingsAction
}
