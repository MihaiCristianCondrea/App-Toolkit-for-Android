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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.local

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchContext
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.data.models.SettingsSearchEntry

/**
 * The rows of one settings page that the settings search can find.
 *
 * Each page binds its own in Koin under a name of its own, such as `named("privacy")`; the
 * settings repository collects every binding. A host adds a page the same way and replaces a
 * Toolkit page's rows by binding its own under that page's name.
 */
fun interface SettingsSearchDataSource {

    /** The rows the page shows for [context], in the page's order. */
    fun searchEntries(context: SettingsSearchContext): List<SettingsSearchEntry>
}
