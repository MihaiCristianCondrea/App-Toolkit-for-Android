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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.fab.ToolkitFab
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalContentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalFabHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalHideTopBarOnScroll
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalPageSnackbarHostState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalScaffoldSnackbars
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTopBarStyleOverride
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTopBarTint
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.forArticle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.frameTint
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.withoutBottom
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab.FabHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab.ToolkitFabColumn
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab.rememberFabScrollBehavior
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar.DefaultSnackbarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar.ScaffoldSnackbars
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalArticleTopBarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalBesideNavigation
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalPageKey
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalPaneRole
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellLayout
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalTopBarScrollMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.FollowScrollWithFrameTint
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.isTopLevelPage
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.TopBarScrollMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.TopBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.PaneRole
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.FrameTint
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states.ArticleTopBarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.modifiers.besideNavigationTitle

/**
 * The frame of a page: an app bar with a back button, and a body under it.
 *
 * [topBarScrollMode] comes from the destination by default. `TopBarScrollMode.Static` keeps the bar
 * expanded and visible without scroll tint, even when the shell hides bars on scroll.
 *
 * The back button closes the page, and any detail open beside it, through the shell navigator.
 * A task the person finishes with a button of its own, such as a cleanup that ends in Done, passes
 * `backButton = false`: the bar keeps its title and actions, and system back still reaches the
 * screen, which handles it the way its own button does.
 * Inside a list-detail pane the frame draws no app bar at all: the scene draws one bar across both
 * panes, titled from each page. A large bar becomes a small one on a window too short for it.
 *
 * The body is laid out edge to edge at the bottom: it reaches behind the system navigation bar,
 * which it receives as [LocalContentPadding] instead, so its lists scroll under the bar rather
 * than stopping at a band above it. The top and the sides are padded here.
 *
 * Pages registered with a title get this frame from the shell; pages that need something under
 * their app bar, such as tabs, call it themselves, and give it `topBarContainerColor()` so it
 * changes colour with the bar as content scrolls under them.
 *
 * Snackbars shown through `rememberScaffoldSnackbars()`, `MessageHost` or
 * [LocalPageSnackbarHostState] appear above the system bars and the buttons, in the Toolkit's
 * normal or error style or as the screen draws them.
 *
 * Floating action buttons come from [fabs], from what the screen inside declares with
 * `ScaffoldFabs`, and from [floatingActionButton] for a button drawn by hand; the frame stacks the
 * described ones in a column at the bottom end.
 *
 * A screen inside can turn the app bar into an article bar with `ScaffoldArticleTopBar`; inside a
 * list-detail pane it reaches the scene's bar over that pane instead.
 *
 * - A navigation page replaces the tab beside a rail or permanent drawer, so it uses tab chrome.
 * - Keep the shared navigation color synchronized with the active page's scroll state.
 * - What sits flush under the bar, such as tabs, takes its colour; a see-through bar has none.
 * - The buttons fold on the scroll the bar takes too, as on a page too short to scroll far.
 * - The hiding behaviour runs after the bar's own, so a large bar collapses before it slides away.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageScaffold(
    title: String,
    modifier: Modifier = Modifier,
    style: TopBarStyle = TopBarStyle.Large,
    actions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    fabs: List<ToolkitFab> = emptyList(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    topBarScrollMode: TopBarScrollMode = LocalTopBarScrollMode.current,
    backButton: Boolean = true,
    navigationButtonStyle: GeneralButtonStyle = GeneralButtonStyle.Tonal,
    content: @Composable () -> Unit,
) {
    val navigator = LocalShellNavigator.current
    val pageKey = LocalPageKey.current
    val pane = LocalPaneRole.current
    val beside = LocalBesideNavigation.current
    val topLevel = pane == PaneRole.None && isTopLevelPage(pageKey)
    val carded = topLevel && beside?.tinted == true
    val declared = LocalTopBarStyleOverride.current ?: if (topLevel) TopBarStyle.Small else style
    val article = remember { ArticleTopBarHost() }
    val resolvedStyle = if (pane == PaneRole.None) {
        LocalShellLayout.current.topBarFor(declared).forArticle(article)
    } else {
        TopBarStyle.Hidden
    }
    val reactsToScroll = topBarScrollMode != TopBarScrollMode.Static
    val scrollBehavior = rememberTopBarScrollBehavior(if (reactsToScroll) resolvedStyle else TopBarStyle.Small)
    val hideTopBar = reactsToScroll && LocalHideTopBarOnScroll.current && pane == PaneRole.None
    val topHide = rememberTopBarHideState()
    val fabHost = remember { FabHost() }
    val snackbarScope = rememberCoroutineScope()
    val snackbars = remember(snackbarHostState, snackbarScope) { ScaffoldSnackbars(snackbarHostState, snackbarScope) }
    val fabScroll = rememberFabScrollBehavior()
    if (beside != null && pane == PaneRole.None) {
        FollowScrollWithFrameTint { if (reactsToScroll) scrollBehavior.frameTint(resolvedStyle) else FrameTint.None }
    }
    val topBarTint: (() -> FrameTint)? = if (reactsToScroll && !carded && pane == PaneRole.None) {
        remember(scrollBehavior, resolvedStyle) { { scrollBehavior.frameTint(resolvedStyle) } }
    } else {
        null
    }
    val contentInsets = when (pane) {
        PaneRole.None -> WindowInsets.safeDrawing
        PaneRole.List -> WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Bottom)
        PaneRole.Detail -> WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Bottom)
    }
    Scaffold(
        modifier = modifier
            .then(if (carded) Modifier.drawBehind { drawRect(beside.frameColor()) } else Modifier)
            .then(if (reactsToScroll) Modifier.nestedScroll(fabScroll.observing(scrollBehavior.nestedScrollConnection)) else Modifier)
            .then(if (hideTopBar) Modifier.nestedScroll(fabScroll.observing(topHide.nestedScrollConnection)) else Modifier)
            .nestedScroll(fabScroll.nestedScrollConnection),
        topBar = {
            HideOnScrollTopBar(topHide, enabled = hideTopBar) {
                ShellTopAppBar(
                    style = resolvedStyle,
                    title = title,
                    navigationIcon = {
                        if (backButton && !topLevel) {
                            Box(
                                modifier = Modifier.padding(
                                    start = MaterialTheme.spacing.small,
                                    end = MaterialTheme.spacing.extraSmall,
                                ),
                            ) {
                                AnimatedIconButtonDirection(
                                    icon = IconSource.Vector(Icons.AutoMirrored.Rounded.ArrowBack),
                                    contentDescription = stringResource(R.string.go_back),
                                    onClick = { if (pageKey != null) navigator.close(pageKey) else navigator.goBack() },
                                    style = navigationButtonStyle,
                                    containerColor = if (navigationButtonStyle == GeneralButtonStyle.Tonal) {
                                        MaterialTheme.colorScheme.surfaceContainerHighest
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                    },
                    actions = actions,
                    scrollBehavior = scrollBehavior.takeIf { reactsToScroll },
                    titleModifier = if (topLevel) Modifier.besideNavigationTitle() else Modifier,
                    colors = if (carded) {
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            scrolledContainerColor = Color.Transparent,
                        )
                    } else {
                        null
                    },
                    article = article,
                )
            }
        },
        containerColor = if (carded) Color.Transparent else MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
            ) {
                ToolkitFabColumn(fabs + fabHost.fabs, expanded = fabScroll.expanded)
                floatingActionButton()
            }
        },
        snackbarHost = { DefaultSnackbarHost(snackbarState = snackbarHostState) },
        contentWindowInsets = contentInsets,
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding.withoutBottom())
                .consumeWindowInsets(padding)
                .then(if (carded) Modifier.clip(RoundedCornerShape(topStart = 24.dp)).background(MaterialTheme.colorScheme.surface) else Modifier),
        ) {
            CompositionLocalProvider(
                LocalContentPadding provides PaddingValues(bottom = padding.calculateBottomPadding()),
                LocalPageSnackbarHostState provides snackbarHostState,
                LocalScaffoldSnackbars provides snackbars,
                LocalFabHost provides fabHost,
                LocalTopBarTint provides topBarTint,
                LocalArticleTopBarHost provides if (pane == PaneRole.None) article else LocalArticleTopBarHost.current,
                content = content,
            )
        }
    }
}
