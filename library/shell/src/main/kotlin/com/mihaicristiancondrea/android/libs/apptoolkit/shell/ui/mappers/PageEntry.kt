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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.mappers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.metadata
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.ContentWidthBox
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.ListPlaceholder
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.PageScaffold
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.ShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalPageKey
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellLayout
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalTopBarScrollMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.DestinationKind
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.PaneRole
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.entries.PageChrome
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.entries.ShellEntryInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.ShellHomeScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.scenes.ListDetailScene
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.effects.ProvideEntranceCue
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.transition
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.views.chrome.ShellChrome

/** The page's own placeholder, or the shell's. */
internal fun pageEntry(graph: ShellGraph, navigator: ShellNavigator, key: NavKey): NavEntry<NavKey> {
    if (key == ShellHomeScreen) {
        return NavEntry(
            key = key,
            contentKey = key.toString(),
            metadata = ShellEntryInfo(kind = DestinationKind.Page, tabIndex = -1, paneRole = PaneRole.None).toMetadata(),
        ) {
            ProvideEntranceCue { ShellChrome(graph, navigator) }
        }
    }
    val destination = graph.destination(key)
    val placeholder: Map<String, Any> = if (destination.paneRole == PaneRole.List) {
        val content: @Composable () -> Unit = destination.placeholder ?: { ListPlaceholder() }
        metadata { put(ListDetailScene.DetailPlaceholderKey, content) }
    } else {
        emptyMap()
    }
    val title = destination.title
    val chrome: Map<String, Any> = if (title != null) {
        PageChrome(
            title = { title(key) },
            actions = destination.actions?.let { actions -> { actions(this, key) } },
            key = key,
            topBarScrollMode = destination.topBarScrollMode,
        ).toMetadata()
    } else {
        emptyMap()
    }
    return NavEntry(
        key = key,
        contentKey = key.toString(),
        metadata = ShellEntryInfo(
            kind = DestinationKind.Page,
            tabIndex = -1,
            paneRole = destination.paneRole,
            transition = destination.transition,
            inNavigation = graph.isInNavigation(key),
        ).toMetadata() +
            placeholder + chrome,
    ) { pageKey ->
        CompositionLocalProvider(
            LocalPageKey provides pageKey,
            LocalTopBarScrollMode provides destination.topBarScrollMode,
        ) {
            ProvideEntranceCue {
                if (destination.scaffold && title != null) {
                    PageScaffold(
                        title = title(pageKey),
                        style = destination.topBar,
                        actions = { destination.actions?.invoke(this, pageKey) },
                        floatingActionButton = { destination.floatingActionButton?.invoke(pageKey) },
                        fabs = destination.floatingActionButtons?.invoke(pageKey).orEmpty(),
                        backButton = destination.backButton,
                    ) {
                        ContentWidthBox(maxWidth = LocalShellLayout.current.maxWidthFor(destination.contentWidth)) {
                            destination.content(pageKey)
                        }
                    }
                } else {
                    destination.content(pageKey)
                }
            }
        }
    }
}
