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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler as SystemBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState as rememberSystemBackState
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalBesideNavigation
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellMotion
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.constants.ActivityMotionConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.constants.ShellMotionConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.styles.motion.CrossActivityBackMotion
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.scenes.MotionSceneStrategy
import kotlin.math.roundToInt

/**
 * A [NavDisplay] whose predictive back is Android's cross-activity back animation.
 *
 * `NavDisplay` alone seeks one `ContentTransform` with the gesture's progress and plays whatever is
 * left of it once back is invoked. Android's animation is not one timeline: while the finger is
 * down the pages move toward one set of rectangles, and once back is invoked they move from
 * wherever they are toward another, with a spring carrying the gesture's speed. No single
 * transition can seek both.
 *
 * So the display is only asked to show the two scenes. Its back handler listens on a private
 * dispatcher, and a handler on the system dispatcher forwards the gesture to it at progress zero,
 * which makes it compose the scene underneath and hold it, with a transition that changes
 * nothing. Every scene is wrapped in a layer that [CrossActivityBackMotion] places in its
 * rectangle each frame. When back is invoked the display completes the pop and holds both scenes
 * for the post-commit phase, which the motion plays from exactly where the gesture left them.
 *
 * Beside a rail or a permanent drawer the display is clipped to its own space, so no page, on its
 * way in or out, is drawn over the navigation, and the back motion leaves the page underneath where
 * it is.
 *
 * When [activityBack] is false at the start of a gesture, the gesture is passed through untouched
 * and seeks [predictivePopTransitionSpec] instead, which suits a move between tabs. A back that is
 * not a gesture and reports no progress, such as a key, plays [popTransitionSpec].
 *
 * [backEnabled] false keeps the display from handling back at all. A display inside a scene that
 * is being covered, such as the tabs under a page that is still opening, is composed for the
 * length of the transition; without it, its handler, registered after the outer display's, would
 * take a back gesture meant for the page. While the software keyboard is visible, the system
 * handles its dismissal instead of starting a destination transition.
 *
 * Handlers composed inside the display, such as an inner display or a drawer, still use the
 * system dispatcher, and win over this one while they are enabled.
 *
 * Feeding a dispatcher through `DirectNavigationEventInput` is the technique of *3 unique
 * predictive back animations you can create with the Navigation Events library* (tunjid.com).
 *
 * The motion reads these when a gesture starts, so they are set once composition has applied.
 *
 * The scene state is a new object whenever the entries change; the forwarder outlives it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T : Any> ShellNavDisplay(
    entries: List<NavEntry<T>>,
    sceneStrategies: List<SceneStrategy<T>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transitionSpec: AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform,
    popTransitionSpec: AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform,
    activityBack: () -> Boolean = { true },
    backEnabled: Boolean = true,
    predictivePopTransitionSpec: AnimatedContentTransitionScope<Scene<T>>.(swipeEdge: Int) -> ContentTransform =
        { popTransitionSpec() },
) {
    val scope = rememberCoroutineScope()
    val shellMotion = LocalShellMotion.current
    val density = LocalDensity.current
    val backMotion = remember(density) {
        with(density) {
            CrossActivityBackMotion(
                scope = scope,
                enteringStartOffsetPx = 96.dp.toPx(),
                displayMarginPx = 8.dp.toPx(),
            )
        }
    }
    val darkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val besideNavigation = LocalBesideNavigation.current != null
    SideEffect {
        backMotion.durationScale = shellMotion.durationScale
        backMotion.darkTheme = darkTheme
        backMotion.besideNavigation = besideNavigation
        backMotion.mirrorRightEdge = shellMotion.followFingerFromRight
    }

    val strategies = remember(sceneStrategies, backMotion) {
        sceneStrategies.map { MotionSceneStrategy(it, backMotion) }
    }
    val sceneState = rememberSceneState(entries = entries, sceneStrategies = strategies, onBack = onBack)
    val displayBackState = rememberNavigationEventState(sceneState)
    var size by remember { mutableStateOf(IntSize.Zero) }
    val currentActivityBack by rememberUpdatedState(activityBack)
    val currentSceneState by rememberUpdatedState(sceneState)
    val forwarder = remember(backMotion) {
        GestureForwarder(
            motion = backMotion,
            activityBack = { currentActivityBack() },
            currentSceneKey = { currentSceneState.currentScene.key },
            displaySize = { size.toSize() },
        )
    }

    CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides forwarder) {
        NavigationBackHandler(sceneState, displayBackState, onBackCompleted = onBack)
    }

    val systemBackState = rememberSystemBackState(NavigationEventInfo.None)
    SystemBackHandler(
        state = systemBackState,
        isBackEnabled = backEnabled && !WindowInsets.isImeVisible && sceneState.currentScene.previousEntries.isNotEmpty(),
        onBackCancelled = { forwarder.cancel() },
        onBackCompleted = { forwarder.complete() },
    )
    LaunchedEffect(systemBackState, forwarder) {
        snapshotFlow { systemBackState.transitionState }.collect { state ->
            if (state is NavigationEventTransitionState.InProgress) forwarder.progress(state.latestEvent)
        }
    }

    val currentPredictive by rememberUpdatedState(predictivePopTransitionSpec)
    NavDisplay(
        sceneState = sceneState,
        navigationEventState = displayBackState,
        modifier = modifier
            .then(if (besideNavigation) Modifier.clipToBounds() else Modifier)
            .onSizeChanged { size = it },
        transitionSpec = transitionSpec,
        popTransitionSpec = popTransitionSpec,
        predictivePopTransitionSpec = { swipeEdge ->
            if (forwarder.drivesMotion) {
                hold((ActivityMotionConstants.DURATION_MILLIS * shellMotion.durationScale).roundToInt() + ShellMotionConstants.HOLD_MARGIN_MILLIS)
            } else {
                currentPredictive(this, swipeEdge)
            }
        },
    )
}

/**
 * Receives the system's back events and replays them to the display's private dispatcher, handing
 * the gesture itself to the back motion.
 */
private class GestureForwarder(
    private val motion: CrossActivityBackMotion,
    private val activityBack: () -> Boolean,
    private val currentSceneKey: () -> Any,
    private val displaySize: () -> Size,
) : NavigationEventDispatcherOwner {
    private val input = DirectNavigationEventInput()
    override val navigationEventDispatcher = NavigationEventDispatcher().apply { addInput(input) }

    /** Whether the gesture under way plays the activity back motion rather than a seeked transition. */
    var drivesMotion = false
        private set
    private var started = false

    /** The display composes the scene underneath and holds it where it is. */
    fun progress(event: NavigationEvent) {
        if (!started) {
            started = true
            drivesMotion = activityBack()
            if (drivesMotion) {
                motion.start(event, currentSceneKey(), displaySize())
                input.backStarted(event.withProgress(0f))
            } else {
                input.backStarted(event)
            }
        }
        if (drivesMotion) motion.progress(event) else input.backProgressed(event)
    }

    /**
     * Completion without a gesture is a key or a button that reported no progress: the display pops
     * with its plain pop transition.
     */
    fun complete() {
        if (started && drivesMotion) motion.commit()
        input.backCompleted()
        started = false
    }

    fun cancel() {
        if (started) {
            if (drivesMotion) motion.cancel()
            input.backCancelled()
        }
        started = false
    }

    private fun NavigationEvent.withProgress(progress: Float) = NavigationEvent(
        touchX = touchX,
        touchY = touchY,
        progress = progress,
        swipeEdge = swipeEdge,
        frameTimeMillis = frameTimeMillis,
    )
}

/**
 * A transition that moves nothing and lasts [durationMillis], so the display keeps both scenes
 * composed while the back motion moves them.
 */
private fun hold(durationMillis: Int): ContentTransform =
    fadeIn(tween(durationMillis), initialAlpha = ShellMotionConstants.HELD_ALPHA) togetherWith fadeOut(tween(durationMillis), targetAlpha = ShellMotionConstants.HELD_ALPHA)
