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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.chrome

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.ShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalBesideNavigation
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalBesideNavigationTransitions
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellLayout
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.DrawerEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.BesideNavigation
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states.FrameScrollTint
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellFrame
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationTint
import kotlinx.coroutines.flow.collectLatest

/**
 * Where the shell's displays are drawn. Beside a rail or a permanent drawer, the navigation is part
 * of this frame rather than of the shell's own screen, so every page opens in the space next to
 * it, like a tab, and the navigation stays where it is: the destination chosen in it stays in view
 * and marked, and choosing another replaces it. Below that width, and on start screens, the frame
 * adds nothing: the chrome draws a bottom bar and a modal drawer, and pages cover them.
 */
@Composable
internal fun ShellFrame(
    graph: ShellGraph,
    navigator: ShellNavigator,
    state: ShellFrameState,
    content: @Composable () -> Unit,
) {
    val layout = LocalShellLayout.current
    val settings = LocalShellSettings.current
    val context = LocalContext.current
    val drawerTelemetry = LocalTelemetry.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val framed = layout.mode.keepsNavigationBeside && navigator.inShell

    LaunchedEffect(layout.mode) { state.railOverlayOpen = false }

    // Beside a rail or a permanent drawer, the navigation and the app bar can share one colour,
    // drawn once behind both, so they read as one frame around the content.
    val tintMode = if (framed) settings.navigationTint else NavigationTint.None
    // Every app bar beside the navigation that follows scrolling, the tabs' and the pages'; the
    // one on top drives the colour.
    val scrollTint = remember { FrameScrollTint() }
    LaunchedEffect(tintMode) {
        when (tintMode) {
            NavigationTint.None -> state.tint.snapTo(0f)
            NavigationTint.Always -> state.tint.snapTo(1f)
            // The bar on top drives it the way Material tints a bar: a large bar blends as it
            // collapses, the others switch, with a spring, once content scrolls under them.
            NavigationTint.OnScroll -> snapshotFlow { scrollTint.current }.collectLatest { target ->
                if (target.snap) {
                    state.tint.snapTo(target.amount)
                } else {
                    state.tint.animateTo(target.amount, spring(stiffness = Spring.StiffnessMediumLow))
                }
            }
        }
    }
    val tinted = tintMode != NavigationTint.None
    val followsScroll = tintMode == NavigationTint.OnScroll
    val untintedColor = MaterialTheme.colorScheme.surface
    val tintedColor = MaterialTheme.colorScheme.surfaceContainer
    val frameColor = if (tinted) Color.Transparent else untintedColor
    val besideNavigation = remember(framed, tinted, followsScroll, untintedColor, tintedColor) {
        if (framed) {
            BesideNavigation(tinted = tinted, scrollTint = scrollTint.takeIf { followsScroll }) {
                if (tinted) lerp(untintedColor, tintedColor, state.tint.value) else untintedColor
            }
        } else {
            null
        }
    }

    // The navigation replaces what is beside it instead of stacking on it: a tab closes the open
    // pages, and an entry swaps them for its own page. Kept across recompositions, as the chrome's
    // are: this frame recomposes on every navigation, and new callbacks would recompose every rail
    // and drawer item with it.
    val callbacks = remember(navigator, state, context, focusManager, keyboardController) {
        NavigationCallbacks(
            onTabClick = { index ->
                state.railOverlayOpen = false
                if (index != navigator.currentTabIndex || navigator.isShowingChild || navigator.pages.size > 1) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
                navigator.closePages()
                navigator.selectTab(index)
            },
            onEntryClick = { entry ->
                state.railOverlayOpen = false
                when (entry) {
                    is DrawerEntry.Link -> if (navigator.pages != listOf(navigator.pages.first(), entry.key)) {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        navigator.closePages()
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
    val highlightedTab = highlightedTab(graph, navigator, layout.listDetail, pagesReplaceTab = true)
    // The page the navigation opened, at the bottom of the pages, stays marked while pages opened
    // from it stack above.
    val selectedEntry = navigator.pages.getOrNull(1)

    Box(
        Modifier
            .fillMaxSize()
            .then(
                if (tinted) {
                    Modifier.drawBehind { drawRect(lerp(untintedColor, tintedColor, state.tint.value)) }
                } else {
                    Modifier
                },
            ),
    ) {
        Row(Modifier.fillMaxSize()) {
            if (framed) {
                when (layout.mode) {
                    ShellLayoutMode.PermanentDrawer -> PermanentDrawerSheet(
                        Modifier.width(300.dp),
                        drawerContainerColor = if (tinted) frameColor else DrawerDefaults.standardContainerColor,
                        windowInsets = DrawerContentInsets,
                    ) {
                        ShellDrawerContent(graph, highlightedTab, showTabs = true, callbacks, selectedEntry)
                    }

                    else -> ShellRail(
                        graph = graph,
                        selectedIndex = highlightedTab,
                        expanded = layout.mode == ShellLayoutMode.ExpandedRail && state.railExpanded,
                        callbacks = callbacks,
                        onMenuClick = { state.openNavigation(layout.mode) },
                        containerColor = frameColor,
                        selectedEntry = selectedEntry,
                    )
                }
            }
            Box(
                Modifier
                    .weight(1f)
                    // The navigation already keeps clear of the start edge's cutout and bars.
                    .then(if (framed) Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start)) else Modifier),
            ) {
                // Always there, whatever the layout, so a window crossing from one layout to
                // another keeps what is shown; its titles only pair up beside the navigation.
                SharedTransitionLayout(Modifier.fillMaxSize()) {
                    CompositionLocalProvider(
                        LocalShellFrame provides state,
                        // Pages the navigation opens beside it are drawn like tabs.
                        LocalBesideNavigation provides besideNavigation,
                        LocalBesideNavigationTransitions provides this,
                        content = content,
                    )
                }
            }
        }
        if (framed && layout.mode == ShellLayoutMode.Rail) {
            RailOverlay(open = state.railOverlayOpen, onDismiss = { state.railOverlayOpen = false }) {
                ShellRail(
                    graph = graph,
                    selectedIndex = highlightedTab,
                    expanded = true,
                    callbacks = callbacks,
                    onMenuClick = { state.railOverlayOpen = false },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    selectedEntry = selectedEntry,
                )
            }
        }
    }
}
