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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions

import androidx.compose.runtime.getValue
import androidx.navigation3.scene.Scene
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.ShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.extensions.shellInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode

/**
 * Whether [from] and [to] replace one another in place: beside a rail or a permanent drawer, the
 * tabs and the pages the navigation lists stand for one another, under a navigation that is
 * already on screen, so neither slides in like a new window. Other pages opened from them still do.
 */
internal fun swapsInPlace(from: Scene<*>, to: Scene<*>, layout: ShellLayoutMode, navigator: ShellNavigator): Boolean =
    layout.keepsNavigationBeside && navigator.inShell && from.takesTabPlace && to.takesTabPlace

/** The shell, the first page over it, or a page the navigation lists. */
internal val Scene<*>.takesTabPlace: Boolean get() = depth <= 1 || entries.first().shellInfo?.inNavigation == true

/**
 * How far into the outer stack a scene starts: 0 for the shell, 1 for the first page over it. A
 * list and its detail count as the list.
 */
internal val Scene<*>.depth: Int get() = previousEntries.size - (entries.size - 1)
