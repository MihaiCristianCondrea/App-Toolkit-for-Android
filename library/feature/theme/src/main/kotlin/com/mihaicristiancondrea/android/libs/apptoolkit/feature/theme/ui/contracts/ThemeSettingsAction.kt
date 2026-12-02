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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.domain.models.ThemeMode

/** Interactions from the theme settings page. */
internal sealed interface ThemeSettingsAction {
    /** Reloads the preferences after a failed read. */
    data object Retry : ThemeSettingsAction

    /** A palette tab opened the pager [page]. */
    data class SelectPaletteTab(val page: Int) : ThemeSettingsAction

    /** A wallpaper color [variant] was picked. */
    data class SelectDynamicPalette(val variant: Int) : ThemeSettingsAction

    /** The static palette [id] was picked; [seasonal] when it is a holiday palette in its season. */
    data class SelectStaticPalette(val id: String, val seasonal: Boolean) : ThemeSettingsAction

    /** A theme [mode] card was picked. */
    data class SelectThemeMode(val mode: ThemeMode) : ThemeSettingsAction

    /** The AMOLED switch was toggled. */
    data class SetAmoledMode(val enabled: Boolean) : ThemeSettingsAction

    /** The note's link to the system display settings was tapped. */
    data object OpenDisplaySettings : ThemeSettingsAction
}
