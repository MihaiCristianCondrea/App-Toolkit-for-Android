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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.scenes

import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene

/**
 * One page filling the window, drawn like a window: opaque and clipped to the display's rounded
 * corners. At full size the clip hides behind the physical corners; while the back gesture
 * shrinks the page, the page keeps the corners the screen had, as a system window does. Beside a
 * rail or a drawer the page's start corners meet the navigation instead, and stay square.
 */
internal data class PageScene<T : Any>(
    override val key: Any,
    val entry: NavEntry<T>,
    override val previousEntries: List<NavEntry<T>>,
) : Scene<T> {
    override val entries: List<NavEntry<T>> = listOf(entry)
    override val content: @Composable () -> Unit = { PageSurface { entry.Content() } }
}
