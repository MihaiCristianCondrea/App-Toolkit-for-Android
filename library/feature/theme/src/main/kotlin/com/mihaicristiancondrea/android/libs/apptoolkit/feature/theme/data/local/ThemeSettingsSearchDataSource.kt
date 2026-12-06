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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.data.local

import androidx.annotation.StringRes
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local.SettingsSearchDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.R
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.ThemeSettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * The theme page's rows the settings search finds. Their labels are the ones the page draws. The
 * AMOLED label, shared with onboarding, and the wallpaper colors label, shared with the palette
 * picker, come from `:library:core:ui`; the rest live in this module.
 */
internal class ThemeSettingsSearchDataSource : SettingsSearchDataSource {

    override fun searchEntries(context: SettingsSearchContext): List<SettingsSearchEntry> = listOf(
        entry(title = R.string.theme_mode, summary = R.string.summary_dark_theme),
        entry(title = CoreUiR.string.amoled_mode),
        entry(title = CoreUiR.string.wallpaper_colors),
        entry(title = R.string.color_palette),
    )

    private fun entry(@StringRes title: Int, @StringRes summary: Int? = null) = SettingsSearchEntry(
        title = title,
        section = R.string.dark_theme,
        destination = ThemeSettingsScreen,
        summary = summary,
    )
}
