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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalContentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalPageSnackbarHostState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalScaffoldSnackbars
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTopBarStyleOverride
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTopBarTint
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects.TransparentNavigationBarEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.forArticle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.frameTint
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.resetTo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.withoutBottom
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.TopBarSearch
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.buttons.ButtonFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.states.ScaffoldSnackbars
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.states.rememberFabScrollBehavior
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab.ToolkitFabColumn
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.HideOnScrollTopBar
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.ShellTopAppBar
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.rememberTopBarHideState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.rememberTopBarScrollBehavior
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.topBarInsets
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar.DefaultSnackbarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.ShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellCapabilities
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellLayout
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.FollowScrollWithFrameTint
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.TopBarScrollMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.TopBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.DestinationKind
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.FrameTint
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states.ShellSearch
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.modifiers.besideNavigationTitle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.R
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellSnackbarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.keepsNavigationBeside
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationCallbacks
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellBottomPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellContentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.states.EntryHosts
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.states.tabEntryKey
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.launch
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * A tab's content with its app bar, buttons, snackbars and bottom bar.
 *
 * The tabs reach the bottom of the window, behind the bars, the banner and the player, and receive
 * what covers them as content padding. The buttons and the snackbars stay above all of it, also once
 * the bottom bar has hidden and taken the system bar's inset with it.
 *
 * - Every destination starts with its bars as it declares them, whatever the last one scrolled them to.
 * - The hiding behaviour runs after the bar's own, so a large bar collapses before it slides away.
 * - One button is both the menu button and the back button, so switching between them cross-fades in
 *   place and the title does not move.
 * - The screen already moves when the drawer opens or a page closes, so the app bar only plays its
 *   click sound here.
 * - The hosts of the buttons are held here, so a screen's buttons still scale out after its entry has
 *   gone.
 * - The content colour is set, since a transparent container would take black from outside.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ShellBody(
    graph: ShellGraph,
    navigator: ShellNavigator,
    searches: ImmutableList<ShellSearch>,
    entryHosts: EntryHosts,
    callbacks: NavigationCallbacks,
    navigationNamesApp: Boolean,
    showMenuButton: Boolean,
    onMenuClick: () -> Unit,
    playerActive: Boolean,
    playerExpansion: () -> Float,
    onBottomDockChange: (Dp) -> Unit,
    tinted: Boolean,
    bottomBar: @Composable () -> Unit,
) {
    val settings = LocalShellSettings.current
    val layout = LocalShellLayout.current
    val density = LocalDensity.current
    val tabIndex = navigator.currentTabIndex
    val tab = graph.tabs[tabIndex]
    val topKey = navigator.currentTabStack.last()
    val destination = graph.destination(topKey)
    val isChild = destination.kind == DestinationKind.Child
    val article = remember(tabIndex, topKey) { entryHosts.articleHostFor(tabEntryKey(tabIndex, topKey)) }
    val style = layout.topBarFor(LocalTopBarStyleOverride.current ?: destination.topBar).forArticle(article)
    val reactsToScroll = destination.topBarScrollMode != TopBarScrollMode.Static
    val topScroll = rememberTopBarScrollBehavior(if (reactsToScroll) style else TopBarStyle.Small)
    val bottomScroll = BottomAppBarDefaults.exitAlwaysScrollBehavior()
    val fabScroll = rememberFabScrollBehavior()
    val hideOnScroll = settings.hideBottomBarOnScroll && !playerActive && LocalShellCapabilities.current.hasBottomNavigationTabs
    val hideTopBar = reactsToScroll && settings.hideTopBarOnScroll
    val topHide = rememberTopBarHideState()
    var bottomBarHeight by remember { mutableIntStateOf(0) }
    val bottomInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
    val hasNavigationBar = LocalShellCapabilities.current.hasBottomNavigationTabs && !layout.mode.keepsNavigationBeside
    val bottomBarShown by remember { derivedStateOf { bottomBarHeight > 0 && playerExpansion() < 1f } }
    TransparentNavigationBarEffect(enabled = hasNavigationBar && bottomBarShown)
    val search = tab.search?.takeIf { !isChild }?.let { TopBarSearch(searches[tabIndex], stringResource(it.hint)) }

    LaunchedEffect(topKey, hideOnScroll, hideTopBar) {
        fabScroll.expanded = true
        topHide.show()
        if (reactsToScroll) launch { topScroll.resetTo(collapsed = style == TopBarStyle.LargeCollapsed) }
        val offset = bottomScroll.state.heightOffset
        if (offset != 0f) animate(offset, 0f) { value, _ -> bottomScroll.state.heightOffset = value }
    }

    FollowScrollWithFrameTint(underneath = true) { if (reactsToScroll) topScroll.frameTint(style) else FrameTint.None }

    val topBarTint: (() -> FrameTint)? = if (reactsToScroll && !tinted) {
        remember(topScroll, style) { { topScroll.frameTint(style) } }
    } else {
        null
    }

    val title = when {
        isChild -> destination.title?.invoke(topKey).orEmpty()
        navigationNamesApp -> stringResource(tab.label)
        else -> stringResource(graph.appTitle)
    }
    val besideNavigation = layout.mode != ShellLayoutMode.BottomBar
    val contentInsets = if (besideNavigation) {
        WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Vertical)
    } else {
        WindowInsets.safeDrawing
    }

    val playerReserve = animateDpAsState(if (playerActive) 80.dp else 0.dp, label = "PlayerReserve")

    val shellSnackbarHost = LocalShellSnackbarHost.current
    val snackbarHostState = shellSnackbarHost?.hostState ?: remember { SnackbarHostState() }
    if (shellSnackbarHost != null) {
        DisposableEffect(shellSnackbarHost) {
            shellSnackbarHost.drawnByTabs++
            onDispose { shellSnackbarHost.drawnByTabs-- }
        }
    }
    val snackbarScope = rememberCoroutineScope()
    val snackbars = remember(snackbarHostState, snackbarScope) { ScaffoldSnackbars(snackbarHostState, snackbarScope) }

    Scaffold(
        modifier = Modifier
            .then(if (reactsToScroll) Modifier.nestedScroll(fabScroll.observing(topScroll.nestedScrollConnection)) else Modifier)
            .then(if (hideTopBar) Modifier.nestedScroll(fabScroll.observing(topHide.nestedScrollConnection)) else Modifier)
            .nestedScroll(fabScroll.nestedScrollConnection)
            .then(if (hideOnScroll) Modifier.nestedScroll(bottomScroll.nestedScrollConnection) else Modifier),
        topBar = {
            val barInsets = topBarInsets(reachesStart = !besideNavigation)
            HideOnScrollTopBar(topHide, enabled = hideTopBar) {
                ShellTopAppBar(
                    style = style,
                    title = title,
                    navigationIcon = {
                        val navigationStyle = if (isChild) GeneralButtonStyle.Tonal else GeneralButtonStyle.Text
                        AnimatedIconButtonDirection(
                            modifier = Modifier
                                .padding(
                                    start = MaterialTheme.spacing.small,
                                    end = MaterialTheme.spacing.extraSmall,
                                )
                                .testTag(if (isChild) "shell_nav_back" else "shell_nav_menu"),
                            visible = isChild || showMenuButton,
                            icon = IconSource.Vector(if (isChild) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Menu),
                            contentDescription = stringResource(
                                if (isChild) CoreUiR.string.go_back else R.string.shell_open_navigation,
                            ),
                            onClick = if (isChild) navigator::goBack else onMenuClick,
                            style = navigationStyle,
                            containerColor = if (navigationStyle == GeneralButtonStyle.Tonal) {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            } else {
                                null
                            },
                            feedback = ButtonFeedback(hapticFeedbackType = null),
                        )
                    },
                    actions = {
                        val motion = MaterialTheme.motionScheme
                        AnimatedContent(
                            targetState = topKey,
                            contentKey = { graph.destination(it) },
                            contentAlignment = Alignment.CenterEnd,
                            transitionSpec = {
                                (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), initialScale = 0.8f))
                                    .togetherWith(fadeOut(motion.defaultEffectsSpec()) + scaleOut(motion.defaultSpatialSpec(), targetScale = 0.8f))
                                    .using(SizeTransform(clip = false))
                            },
                            label = "ShellActions",
                        ) { key ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                graph.destination(key).actions?.invoke(this, key)
                            }
                        }
                        OverflowMenu(graph.overflow, callbacks, visible = !isChild)
                    },
                    scrollBehavior = topScroll.takeIf { reactsToScroll },
                    titleModifier = if (isChild) Modifier else Modifier.besideNavigationTitle(),
                    windowInsets = barInsets,
                    search = search,
                    colors = if (tinted) {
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
        bottomBar = {
            HideOnScrollBottomBar(
                scrollBehavior = if (hideOnScroll) bottomScroll else null,
                modifier = Modifier
                    .onSizeChanged { size ->
                        bottomBarHeight = size.height
                        onBottomDockChange(with(density) { size.height.toDp() })
                    }
                    .graphicsLayer {
                        val expansion = playerExpansion()
                        translationY = size.height * expansion
                        alpha = 1f - expansion
                    },
            ) {
                bottomBar()
            }
        },
        floatingActionButton = {
            AnimatedContent(
                targetState = tabIndex to topKey,
                contentKey = { (index, key) -> index to key::class },
                transitionSpec = {
                    (scaleIn(initialScale = 0.6f) + fadeIn()) togetherWith (scaleOut(targetScale = 0.6f) + fadeOut())
                },
                label = "FloatingActionButton",
            ) { (index, key) ->
                val shown = graph.destination(key)
                val fab = shown.floatingActionButton
                val host = remember(index, key) { entryHosts.fabHostFor(tabEntryKey(index, key)) }
                val described = shown.floatingActionButtons?.invoke(key).orEmpty() + host.fabs
                if (fab != null || described.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .padding(bottom = playerReserve.value)
                            .offset { IntOffset(0, -(bottomInsets.getBottom(this) - bottomBarHeight).coerceAtLeast(0)) }
                            .graphicsLayer { alpha = 1f - playerExpansion() },
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
                    ) {
                        ToolkitFabColumn(described, expanded = fabScroll.expanded)
                        fab?.invoke(key)
                    }
                }
            }
        },
        snackbarHost = {
            DefaultSnackbarHost(
                snackbarState = snackbarHostState,
                modifier = Modifier
                    .padding(bottom = playerReserve.value)
                    .offset { IntOffset(0, -(bottomInsets.getBottom(this) - bottomBarHeight).coerceAtLeast(0)) },
            )
        },
        contentWindowInsets = contentInsets,
        containerColor = if (tinted) Color.Transparent else MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) { scaffoldPadding ->
        val contentPadding = ShellContentPadding(
            scaffoldPadding = scaffoldPadding,
            systemInsets = bottomInsets,
            density = density,
        )
        Box(
            Modifier
                .fillMaxSize()
                .padding(contentPadding.withoutBottom())
                .consumeWindowInsets(contentPadding)
                .then(if (tinted) Modifier.clip(RoundedCornerShape(topStart = 24.dp)).background(MaterialTheme.colorScheme.surface) else Modifier),
        ) {
            CompositionLocalProvider(
                LocalContentPadding provides ShellBottomPadding(contentPadding = contentPadding, playerReserve = playerReserve),
                LocalPageSnackbarHostState provides snackbarHostState,
                LocalScaffoldSnackbars provides snackbars,
                LocalTopBarTint provides topBarTint,
            ) {
                TabsNavDisplay(graph, navigator, searches, entryHosts)
            }
        }
    }
}
