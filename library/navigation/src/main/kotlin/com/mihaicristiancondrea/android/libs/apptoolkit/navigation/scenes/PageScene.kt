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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.scenes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.compositions.LocalBesideNavigation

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

/**
 * Draws [content] as a window would: on the theme's surface, clipped to the display's corners, with
 * `onSurface` as the content colour.
 */
@Composable
internal fun PageSurface(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(rememberDeviceCornerShape(squareStart = LocalBesideNavigation.current != null))
            .background(MaterialTheme.colorScheme.surface),
    ) {
        // Provide the surface content color for text outside Material surfaces, which otherwise defaults to black.
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface, content = content)
    }
}
