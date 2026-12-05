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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.search

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.settingsSearchProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.R
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.ThemeSettingsScreen

/**
 * The theme page's rows the settings search finds. Their labels are the ones the page draws. The
 * AMOLED label, shared with onboarding, and the wallpaper colors label, shared with the palette
 * picker, come from `:library:core:ui`; the rest live in this module.
 */
internal val themeSettingsSearch = settingsSearchProvider(section = R.string.dark_theme, destination = ThemeSettingsScreen) {
    preference(R.string.theme_mode, summary = R.string.summary_dark_theme)
    preference(CoreUiR.string.amoled_mode)
    preference(CoreUiR.string.wallpaper_colors)
    preference(R.string.color_palette)
}
