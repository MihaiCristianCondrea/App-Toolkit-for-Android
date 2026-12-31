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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.views.chrome

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.compositions.LocalShowBottomBarLabels
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.frameTint
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.ShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellCapabilities
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellLayout
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.ShellBackHandler
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.DrawerEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states.ShellSearch
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellChrome
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellFrame
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.keepsNavigationBeside
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationCallbacks
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationTint
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellChromeController
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.states.EntryHosts
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.states.rememberPlayerExpansion
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.states.tabEntryKey
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.styles.DrawerContentInsets
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.transformers.highlightedTab
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

/**
 * The shell: app bar, tab content, and the navigation surface [LocalShellLayout] asks for, with the
 * player docked above the bottom edge and the banner on the bottom navigation bar, the only place it
 * shows.
 *
 * The player sits under the drawer and the modal rail, so opening either covers it. Beside a permanent
 * drawer it docks next to the drawer and covers it only when expanded.
 *
 * - The body is composed in one place for every layout, inside a drawer that stays closed and empty
 *   where the navigation is beside it. Compose restores saved state by place, so a second one would
 *   lose an open sheet or a scroll position whenever the window turns or folds.
 * - Beside a rail or a permanent drawer the navigation belongs to [ShellFrame], so pages open next to
 *   it. Below that width the bottom bar and the modal drawer are drawn here, and pages cover them.
 * - The hosts of a tab screen's buttons and article bar live as long as the screen's entry.
 * - The controller and the list of searches stay the same objects, so the bars and drawers can skip.
 *   `LocalShellChrome` is static: a new controller would recompose everything on every navigation.
 * - The player's expansion is read as a yes or no, and the bottom inset where the player lays out, so
 *   the chrome does not recompose on every frame of either.
 * - Back handlers are composed only while they are needed, so they register after the displays' and
 *   win. None acts while a page is on top, since the shell stays composed under it.
 */
@Composable
internal fun ShellChrome(graph: ShellGraph, navigator: ShellNavigator) {
    val settings = LocalShellSettings.current
    val layout = LocalShellLayout.current
    val frame = LocalShellFrame.current
    val context = LocalContext.current
    val drawerTelemetry = LocalTelemetry.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val playerExpansion = rememberPlayerExpansion()
    val playerCollapsed by remember { derivedStateOf { playerExpansion.value == 0f } }
    var bottomDock by remember { mutableStateOf(0.dp) }
    val searches: ImmutableList<ShellSearch> = rememberSaveable(
        graph.tabs.size,
        saver = listSaver(
            save = { list -> list.map { it.query } },
            restore = { queries ->
                if (queries.size == graph.tabs.size) {
                    queries.map(::ShellSearch).toImmutableList()
                } else {
                    graph.tabs.map { ShellSearch() }.toImmutableList()
                }
            },
        ),
    ) { graph.tabs.map { ShellSearch() }.toImmutableList() }
    val entryHosts = remember { EntryHosts() }
    LaunchedEffect(navigator, graph) {
        snapshotFlow {
            graph.tabs.indices.flatMapTo(HashSet()) { tab -> navigator.tabStack(tab).map { tabEntryKey(tab, it) } }
        }.collect { live -> entryHosts.retainOnly(live) }
    }

    val player = graph.player?.takeIf { settings.accessoryMode.showsPlayer }
    val playerActive = player?.isActive?.invoke() == true
    val banner = graph.banner?.takeIf { settings.accessoryMode.showsBanner }

    LaunchedEffect(layout.mode) {
        drawerState.snapTo(DrawerValue.Closed)
    }

    val wide = frame != null && layout.mode.keepsNavigationBeside
    val callbacks = remember(navigator, drawerState, scope, context, focusManager, keyboardController) {
        NavigationCallbacks(
            onTabClick = { index ->
                if (drawerState.isOpen) scope.launch { drawerState.close() }
                if (index != navigator.currentTabIndex || navigator.isShowingChild) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
                navigator.selectTab(index)
            },
            onEntryClick = { entry ->
                if (drawerState.isOpen) scope.launch { drawerState.close() }
                when (entry) {
                    is DrawerEntry.Link -> {
                        if (navigator.currentKey != entry.key) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                        navigator.navigate(entry.key)
                    }
                    is DrawerEntry.Action -> {
                        entry.analyticsEvent?.let(drawerTelemetry::logEvent)
                        entry.onClick(context)
                    }
                    DrawerEntry.Spacer -> Unit
                }
            },
        )
    }
    val openNavigation: () -> Unit = remember(wide, frame, layout.mode, drawerState, scope) {
        {
            when {
                wide -> frame.openNavigation(layout.mode)
                layout.mode == ShellLayoutMode.BottomBar -> scope.launch { drawerState.open() }
            }
        }
    }
    val currentOpenNavigation by rememberUpdatedState(openNavigation)
    val showsMenuButton = layout.mode == ShellLayoutMode.BottomBar
    val chrome = remember(showsMenuButton) { ShellChromeController(showsMenuButton = showsMenuButton, openNavigation = { currentOpenNavigation() }) }
    val highlightedTab = highlightedTab(graph, navigator, layout.listDetail)

    val tintMode = if (wide) settings.navigationTint else NavigationTint.None
    val tinted = tintMode != NavigationTint.None

    val untintedColor = MaterialTheme.colorScheme.surface
    val tintedColor = MaterialTheme.colorScheme.surfaceContainer
    val frameTint = frame?.tint
    CompositionLocalProvider(LocalShellChrome provides chrome) {
        Box(
            Modifier
                .fillMaxSize()
                .then(
                    if (tinted && frameTint != null) {
                        Modifier.drawBehind { drawRect(lerp(untintedColor, tintedColor, frameTint.value)) }
                    } else {
                        Modifier
                    },
                ),
        ) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = !wide && !navigator.isShowingChild && playerCollapsed,
                drawerContent = {
                    ModalDrawerSheet(drawerState, windowInsets = DrawerContentInsets) {
                        if (!wide) {
                            ShellDrawerContent(
                                graph = graph,
                                selectedIndex = highlightedTab,
                                showTabs = false,
                                callbacks = callbacks,
                            )
                        }
                    }
                },
            ) {
                Box(Modifier.fillMaxSize()) {
                    ShellBody(
                        graph = graph,
                        navigator = navigator,
                        searches = searches,
                        entryHosts = entryHosts,
                        callbacks = callbacks,
                        navigationNamesApp = layout.mode == ShellLayoutMode.PermanentDrawer ||
                            (layout.mode == ShellLayoutMode.ExpandedRail && frame?.railExpanded == true),
                        showMenuButton = chrome.showsMenuButton,
                        onMenuClick = openNavigation,
                        playerActive = playerActive,
                        playerExpansion = { playerExpansion.value },
                        onBottomDockChange = { bottomDock = it },
                        tinted = tinted,
                    ) {
                        if (!wide && LocalShellCapabilities.current.hasBottomNavigationTabs) {
                            Column {
                                BannerSlot(banner, visible = !playerActive)
                                ShellNavigationBar(
                                    tabs = graph.tabs,
                                    selectedIndex = highlightedTab,
                                    callbacks = callbacks,
                                    short = settings.navigationBarStyle == NavigationBarStyle.Short,
                                    alwaysShowLabels = LocalShowBottomBarLabels.current,
                                )
                            }
                        } else {
                            SystemBottomInset()
                        }
                    }
                    if (player != null) {
                        ShellPlayerOverlay(
                            player = player,
                            active = playerActive,
                            expansion = playerExpansion,
                            dockBottom = { bottomDock },
                            dockStart = 0.dp,
                        )
                    }
                }
            }

            val shellOnTop = navigator.pages.size == 1
            if (shellOnTop && drawerState.isOpen) {
                ShellBackHandler { scope.launch { drawerState.close() } }
            }
            val search = searches[navigator.currentTabIndex]
            if (shellOnTop && !navigator.isShowingChild && graph.tabs[navigator.currentTabIndex].search != null && search.query.isNotEmpty()) {
                ShellBackHandler {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    search.query = ""
                }
            }
        }
    }
}

/**
 * An empty bottom bar slot as tall as the system's bottom inset, which the content, the buttons
 * and the docked player rest on where there is no bottom bar to do it.
 */
@Composable
private fun SystemBottomInset() {
    Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)))
}
