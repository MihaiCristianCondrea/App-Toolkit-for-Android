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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.AnalyticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.chrome.ReportAppUserProperties
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics.appEntryEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics.appEntryPoint

import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilities
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.mappers.toShellCapabilitiesUiModel
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.extensions.shellInfo
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.util.Consumer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigationevent.NavigationEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.mappers.motionScheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalEntranceReplay
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalEntranceStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalHideTopBarOnScroll
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTopBarStyleOverride
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.rememberTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.ContentWidthBox
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.ListPlaceholder
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.PageScaffold
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar.DefaultSnackbarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.ShellHomeScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.ShellNavDisplay
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.ShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalPageKey
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellCapabilities
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellLayout
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellMotion
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalTopBarScrollMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.DestinationKind
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.PaneRole
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutPolicy
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.rememberShellLayoutInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.ScreenTransition
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.styles.motion.rememberShellMotion
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.rememberShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.scenes.ListDetailScene
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.scenes.ListDetailSceneStrategy
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.entries.PageChrome
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.scenes.PageSceneStrategy
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.entries.ShellEntryInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.chrome.ProvideEntranceCue
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.chrome.ShellChrome
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.chrome.ShellFrame
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.chrome.ShellSnackbarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.chrome.keepsNavigationBeside
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.chrome.rememberShellFrameState
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.chrome.transition
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellPreferences
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.compositions.LocalShellSnackbarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories.ShellPreferencesRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.BackEdgeStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationTint
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import java.io.IOException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * The whole app below the activity: every tab, page, bar, rail, drawer and transition described
 * by [graph].
 *
 * Call it once, from the activity's `setContent`, inside the app's theme (`AppTheme`), with
 * edge-to-edge enabled. The activity stays the only one the app has; pages replace the activities
 * it would otherwise open, including their animation and the system back gesture.
 *
 * The intents the activity receives, the one it was launched with and any that arrive while it
 * runs, open the destinations the graph's `deepLinks` map them to. An activity that should
 * receive new intents instead of being recreated declares `launchMode="singleTop"`.
 *
 * Work that needs the activity itself, such as a consent form, an in-app review, an update flow,
 * a purchase, or a permission request, is done from the page that needs it, with
 * `LocalActivity.current` and `rememberLauncherForActivityResult`: every page is composed inside
 * the one activity.
 *
 * - A cold start waits a frame for the stored settings rather than drawing a layout it would
 *   replace a frame later. A storage read failure falls back to the last known or default settings
 *   so the root shell still launches.
 * - The app's start decision is awaited alongside the settings and saved once the navigator is
 *   composed with it. The navigator restores its own stack after recreation, so a rotation draws at
 *   once instead of deciding again.
 * - The intent listener is registered before anything can return, so an intent that arrives while
 *   the settings or the start load is kept for the navigator.
 * - The start tab is the developer options' choice, then the app's choice at launch, then the
 *   graph's.
 * - With the tint always on, the bar is tinted on the first frame rather than snapped to it a frame
 *   later.
 * - The tempo is the theme's motion scheme, so Material's components, the entrances and the shell's
 *   own motion keep one pace.
 * - Every page and the chrome report through the telemetry provided here; an app's own provider, if
 *   any, is kept.
 * - Text drawn outside any Material surface takes the theme's colour instead of black.
 * - Beside a rail or a permanent drawer, the displays sit next to the navigation, so pages open
 *   there; otherwise the frame adds nothing.
 * - The backdrop is seen around the pages while the back gesture shrinks them, as behind closing
 *   windows.
 * - Pages move as their destination declares, like activities by default; the predictive gesture on
 *   anything but the activity transition seeks it instead.
 * - The shell's snackbars show in the tabs' scaffold, above the bottom bar. On a start screen or
 *   under a page no tab scaffold is composed, so they show here instead, at the bottom of the
 *   window, rather than waiting for the tabs to come back.
 *
 * @param graph The tabs, pages, bars and deep links the shell draws.
 * @param modifier Applied to the root of the shell, around the frame, the pages and the snackbars.
 * @param start Where a fresh launch opens, instead of the graph's `start`: a tab, or a page shown
 * as a start screen before the shell.
 * @param resolveStart Decides [start] at launch from stored state, such as a welcome screen until
 * the person has seen it once. Nothing is drawn until it returns; null or an [IOException] (including
 * storage failures) keeps [start]. Keep the splash screen up until [onReady].
 * @param preferences Where the shell keeps its settings. By default a DataStore of its own; an app
 * with a settings store supplies its own implementation, which then owns its `defaults`. Pass a
 * remembered instance, not a new one on every composition.
 * @param defaults The app's own shell defaults, usually `appToolkitDefaults { }.shell`: what a
 * setting nobody chose in the developer options reads as, and what a reset returns to. Only used
 * for the shell's own store, when [preferences] is null.
 * @param onReady Called once the first frame of the app is composed, the settings and the start
 * decided: the moment to let the splash screen go. Called once for each activity instance, so
 * again after the activity is recreated, as a rotation does.
 * @param onDestinationChanged Called with the destination on top whenever it changes, first with
 * the one the app opens on: for analytics and the like.
 * @param layoutPolicy The window widths at which the navigation changes form, and how wide content
 * may grow on large windows. The graph's `NavigationDefaults.layoutPolicy` unless given.
 * @param snackbarHostState Where the tabs' scaffold shows its snackbars. Pass one to show messages
 * that belong to the whole app, such as those of the activity's own view model, above the bottom
 * bar with the rest: `MessageHost(viewModel, snackbarHostState = it, drawHost = false)`.
 * While no tab is on screen, on a start screen or under a page, the shell shows them at the bottom
 * of the window instead. The shell keeps a host of its own by default.
 */
@Composable
fun ShellHost(
    graph: ShellGraph,
    modifier: Modifier = Modifier,
    start: NavKey? = null,
    resolveStart: (suspend () -> NavKey?)? = null,
    preferences: ShellPreferencesRepository? = null,
    defaults: ShellSettings = ShellSettings(),
    onReady: () -> Unit = {},
    onDestinationChanged: (NavKey) -> Unit = {},
    layoutPolicy: ShellLayoutPolicy = graph.defaults.layoutPolicy,
    snackbarHostState: SnackbarHostState? = null,
) {
    val context = LocalContext.current
    val shellSnackbars = snackbarHostState ?: remember { SnackbarHostState() }
    val shellSnackbarHost = remember(shellSnackbars) { ShellSnackbarHost(shellSnackbars) }
    val store = preferences ?: remember(context, defaults) { ShellPreferencesRepository(context, defaults) }
    val settingsFlow = remember(store) {
        store.settings.catch { throwable ->
            if (throwable is IOException) emit(store.lastKnown ?: store.defaults) else throw throwable
        }
    }
    val settings by settingsFlow.collectAsStateWithLifecycle(initialValue = store.lastKnown)
    var startDecided by rememberSaveable { mutableStateOf(resolveStart == null) }
    var decidedStart by remember { mutableStateOf(if (startDecided) StartDecision(key = start) else null) }
    if (!startDecided && resolveStart != null) {
        LaunchedEffect(Unit) {
            val resolved = try {
                resolveStart()
            } catch (_: IOException) {
                null
            }
            decidedStart = StartDecision(key = resolved ?: start)
        }
    }
    val newIntents = rememberNewIntents()
    val current = settings ?: return
    val launchStart = decidedStart ?: return

    val activity = LocalActivity.current
    val layoutInfo = rememberShellLayoutInfo(layoutPolicy, current.layoutMode, current.limitContentWidth)
    val capabilities = remember(graph, layoutPolicy) { graph.toShellCapabilities(policy = layoutPolicy).toShellCapabilitiesUiModel() }
    val motion = rememberShellMotion(
        tabStyle = current.tabTransition,
        durationScale = current.animationSpeed.durationScale,
        followFingerFromRight = current.backEdgeStyle == BackEdgeStyle.FollowFinger,
    )
    val startKey = graph.startOptions.getOrNull(current.startOverride) ?: launchStart.key ?: graph.start
    val navigator = rememberShellNavigator(graph, onExit = { activity?.finish() }, start = startKey)
    if (!startDecided) {
        SideEffect { startDecided = true }
    }
    val frameState = rememberShellFrameState(
        mode = layoutInfo.mode,
        initialTint = if (layoutInfo.mode.keepsNavigationBeside && current.navigationTint == NavigationTint.Always) 1f else 0f,
    )
    DeepLinks(graph, navigator, newIntents)
    ReportAppUserProperties(telemetry = rememberTelemetry())
    val currentOnDestinationChanged by rememberUpdatedState(onDestinationChanged)
    LaunchedEffect(navigator) {
        snapshotFlow { navigator.currentKey }.distinctUntilChanged().collect { currentOnDestinationChanged(it) }
    }
    val currentOnReady by rememberUpdatedState(onReady)
    LaunchedEffect(Unit) { currentOnReady() }
    val sceneStrategies = remember(layoutInfo.listDetail) {
        listOf(ListDetailSceneStrategy<NavKey>(layoutInfo.listDetail), PageSceneStrategy())
    }

    MaterialExpressiveTheme(
        colorScheme = MaterialTheme.colorScheme,
        motionScheme = current.motionTempo.motionScheme(),
        shapes = MaterialTheme.shapes,
        typography = MaterialTheme.typography,
    ) {
        CompositionLocalProvider(
            LocalTelemetry provides rememberTelemetry(),
            LocalShellGraph provides graph,
            LocalShellNavigator provides navigator,
            LocalShellPreferences provides store,
            LocalShellSettings provides current,
            LocalShellLayout provides layoutInfo,
            LocalShellCapabilities provides capabilities,
            LocalShellMotion provides motion,
            LocalTopBarStyleOverride provides current.topBarOverride.style,
            LocalHideTopBarOnScroll provides current.hideTopBarOnScroll,
            LocalEntranceStyle provides current.entranceStyle,
            LocalEntranceReplay provides current.entranceReplay,
            LocalShellSnackbarHost provides shellSnackbarHost,
            LocalContentColor provides MaterialTheme.colorScheme.onBackground,
        ) {
            val entries = rememberDecoratedNavEntries(
                backStack = navigator.pages,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = { key -> pageEntry(graph, navigator, key) },
            )
            Box(modifier.fillMaxSize()) {
                ShellFrame(graph, navigator, frameState) {
                    ShellNavDisplay(
                        entries = entries,
                        sceneStrategies = sceneStrategies,
                        onBack = { navigator.popPage() },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceDim),
                        transitionSpec = {
                            if (swapsInPlace(initialState, targetState, layoutInfo.mode, navigator)) {
                                motion.tabs.inPlace()
                            } else {
                                motion.screens.forward(targetState.transition(graph, layoutInfo.mode))
                            }
                        },
                        popTransitionSpec = {
                            if (swapsInPlace(initialState, targetState, layoutInfo.mode, navigator)) {
                                motion.tabs.inPlace(back = true)
                            } else {
                                motion.screens.back(initialState.transition(graph, layoutInfo.mode))
                            }
                        },
                        activityBack = {
                            graph.transitionOf(navigator.pages.last(), layoutInfo.mode) == ScreenTransition.Activity
                        },
                        predictivePopTransitionSpec = { swipeEdge ->
                            motion.screens.back(
                                initialState.transition(graph, layoutInfo.mode),
                                mirrored = motion.followFingerFromRight && swipeEdge == NavigationEvent.EDGE_RIGHT,
                            )
                        },
                    )
                }
                if (shellSnackbarHost.drawnByTabs == 0) {
                    DefaultSnackbarHost(
                        snackbarState = shellSnackbars,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)),
                    )
                }
            }
        }
    }
}

/** Where a launch opens, as the app decided it: null leaves it to the graph. */
private class StartDecision(val key: NavKey?)

/**
 * The intents the activity receives while it runs, buffered until [DeepLinks] can open them. Empty
 * where there is no activity to deliver them.
 */
@Composable
private fun rememberNewIntents(): Channel<Intent> {
    val activity = LocalActivity.current as? ComponentActivity
    val intents = remember { Channel<Intent>(Channel.UNLIMITED) }
    if (activity != null) {
        DisposableEffect(activity, intents) {
            val listener = Consumer<Intent> { intent -> intents.trySend(intent) }
            activity.addOnNewIntentListener(listener)
            onDispose { activity.removeOnNewIntentListener(listener) }
        }
    }
    return intents
}

/**
 * Opens the destinations the activity's intents ask for: the launch intent once, not again when
 * the activity is recreated, and every intent in [newIntents], including those that arrived before
 * the navigator existed.
 */
@Composable
private fun DeepLinks(graph: ShellGraph, navigator: ShellNavigator, newIntents: ReceiveChannel<Intent>) {
    val activity = LocalActivity.current
    val telemetry: AnalyticsReporter = rememberTelemetry()
    var launchHandled by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(navigator) {
        if (!launchHandled) {
            launchHandled = true
            activity?.intent?.let { intent -> openIntent(intent, graph, navigator, telemetry) }
        }
    }
    LaunchedEffect(graph, navigator, newIntents) {
        for (intent in newIntents) {
            openIntent(intent, graph, navigator, telemetry)
        }
    }
}

/**
 * Reports where [intent] opened the app from, when that is certain, and opens the destination it
 * asks for. It runs once per intent: the launch intent is not seen again after a configuration
 * change or process death, so neither counts as an entry.
 */
private fun openIntent(intent: Intent, graph: ShellGraph, navigator: ShellNavigator, telemetry: AnalyticsReporter) {
    appEntryPoint(intent = intent, graph = graph)?.let { entryPoint ->
        telemetry.logEvent(event = appEntryEvent(entryPoint = entryPoint))
    }
    graph.keyFor(intent)?.let(navigator::navigate)
}

/**
 * Whether [from] and [to] replace one another in place: beside a rail or a permanent drawer, the
 * tabs and the pages the navigation lists stand for one another, under a navigation that is
 * already on screen, so neither slides in like a new window. Other pages opened from them still do.
 */
private fun swapsInPlace(from: Scene<*>, to: Scene<*>, layout: ShellLayoutMode, navigator: ShellNavigator): Boolean =
    layout.keepsNavigationBeside && navigator.inShell && from.takesTabPlace && to.takesTabPlace

/** The shell, the first page over it, or a page the navigation lists. */
private val Scene<*>.takesTabPlace: Boolean get() = depth <= 1 || entries.first().shellInfo?.inNavigation == true

/**
 * How far into the outer stack a scene starts: 0 for the shell, 1 for the first page over it. A
 * list and its detail count as the list.
 */
private val Scene<*>.depth: Int get() = previousEntries.size - (entries.size - 1)

/** The page's own placeholder, or the shell's. */
private fun pageEntry(graph: ShellGraph, navigator: ShellNavigator, key: NavKey): NavEntry<NavKey> {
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
