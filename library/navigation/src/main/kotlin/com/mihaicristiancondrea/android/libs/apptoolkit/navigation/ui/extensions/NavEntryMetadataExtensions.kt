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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.extensions

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.Scene
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.entries.PageChrome
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.entries.ShellEntryInfo

/** What the shell keeps with this entry, or null for an entry it did not make. */
val NavEntry<*>.shellInfo: ShellEntryInfo?
    get() = metadata[ShellEntryInfo.Key]

/** What the shell keeps with the entry on top of this scene. */
val Scene<*>.topShellInfo: ShellEntryInfo?
    get() = entries.lastOrNull()?.shellInfo

/** The title and app bar actions of a page, or null for a tab. */
val NavEntry<*>.pageChrome: PageChrome?
    get() = metadata[PageChrome.Key]
