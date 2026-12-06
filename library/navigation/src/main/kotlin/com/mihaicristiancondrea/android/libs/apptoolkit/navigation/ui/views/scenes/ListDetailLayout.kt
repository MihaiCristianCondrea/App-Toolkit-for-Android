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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.get
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalArticleTopBarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalBesideNavigation
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalPaneRole
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellMotion
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.constants.ListDetailConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.extensions.pageChrome
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.topbars.ListDetailTopBar
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.destinations.PaneRole
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.TopBarScrollMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states.ArticleTopBarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.styles.ContentCardShape
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.FollowScrollWithFrameTint
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.FrameTint
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.modifiers.besideNavigationTitle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.modifiers.requiredWidthOf
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.modifiers.widthOf
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects.isTopLevelPage
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** The back gesture on a detail as last seen, kept for the moment back completes. */
private class ListDetailGesture {
    var fromDetailSide: Boolean = false
    var progress: Float = 0f

    fun clear() {
        fromDetailSide = false
        progress = 0f
    }
}




@Composable
internal fun <T : Any> ListDetailLayout(
    listEntry: NavEntry<T>,
    detailEntry: NavEntry<T>?,
    closeDetail: () -> Unit,
    closeList: () -> Unit,
    framed: Boolean,
) {
    val motion = LocalShellMotion.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    // A second back, or a drag, while a close plays must not close again and pop the list too.
    val closeGuard = remember { CloseGuard(scope) }
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val hasDetail = detailEntry != null

    // Where the separator rests, as the list's share of the width. The person moves it.
    var restingFraction by rememberSaveable { mutableFloatStateOf(ListDetailConstants.DEFAULT_LIST_FRACTION) }
    // Inside a tab the list fills the width until a detail opens; the detail then slides in
    // beside it rather than appearing at once.
    val fraction = remember { Animatable(if (framed) restingFraction else 1f) }
    if (!framed) {
        LaunchedEffect(Unit) {
            fraction.animateTo(restingFraction, tween((350 * motion.durationScale).roundToInt()))
        }
    }

    // From the list edge, the separator follows Back; from the detail edge, the pane shrinks toward the list.
    // Read frame-changing state during layout or drawing to avoid recomposing panes on every drag frame.
    val backState = rememberNavigationEventState(NavigationEventInfo.None)
    val detailEdge = if (direction > 0f) NavigationEvent.EDGE_RIGHT else NavigationEvent.EDGE_LEFT
    val latestEvent: () -> NavigationEvent? = {
        (backState.transitionState as? NavigationEventTransitionState.InProgress)?.latestEvent
    }
    // The separator under the finger, ahead of [fraction] until the drag ends.
    var dragging by remember { mutableStateOf(false) }
    val dragFraction = remember { mutableFloatStateOf(0f) }
    val baseFraction: () -> Float = { if (dragging) dragFraction.floatValue else fraction.value }
    val shownFraction: () -> Float = {
        val event = latestEvent()
        if (event != null && event.swipeEdge == detailEdge) {
            baseFraction()
        } else {
            lerp(baseFraction(), 1f, event?.progress ?: 0f)
        }
    }
    // How far the detail has shrunk in place, and how visible it still is, once released.
    val inPlace = remember { Animatable(0f) }
    val inPlaceAlpha = remember { Animatable(1f) }
    // The gesture as last seen, for the moment back completes: the state may be idle by then.
    val lastGesture = remember { ListDetailGesture() }
    LaunchedEffect(backState, detailEdge) {
        snapshotFlow { latestEvent() }.collect { event ->
            if (event != null) {
                lastGesture.fromDetailSide = event.swipeEdge == detailEdge
                lastGesture.progress = event.progress
            }
        }
    }
    val detailShrink: () -> Float = {
        val event = latestEvent()
        if (event != null && event.swipeEdge == detailEdge) event.progress else inPlace.value
    }
    val slideToPop: suspend () -> Unit = {
        fraction.animateTo(1f, tween((200 * motion.durationScale).roundToInt()))
        closeDetail()
        // Settle outside the close guard so a quick back on a newly opened detail is not ignored.
        scope.launch {
            fraction.animateTo(restingFraction, tween((350 * motion.durationScale).roundToInt()))
        }
    }
    val shrinkToPop: suspend (from: Float) -> Unit = { from ->
        val duration = (200 * motion.durationScale).roundToInt()
        inPlace.snapTo(from)
        coroutineScope {
            launch { inPlaceAlpha.animateTo(0f, tween(duration)) }
            inPlace.animateTo(1f, tween(duration))
        }
        closeDetail()
        inPlace.snapTo(0f)
        inPlaceAlpha.snapTo(1f)
    }
    NavigationBackHandler(
        state = backState,
        isBackEnabled = hasDetail,
        onBackCancelled = { lastGesture.clear() },
        onBackCompleted = {
            val fromDetail = lastGesture.fromDetailSide
            val progress = lastGesture.progress
            lastGesture.clear()
            closeGuard.launch {
                if (fromDetail) {
                    shrinkToPop(progress)
                } else {
                    fraction.snapTo(lerp(fraction.value, 1f, progress))
                    slideToPop()
                }
            }
        },
    )

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val panesWidth = maxWidth - ListDetailConstants.SEPARATOR_WIDTH
        val listWidth: () -> Dp = { panesWidth * shownFraction() }
        // The detail keeps the width it rests at while it slides out, rather than squeezing.
        val detailWidth: () -> Dp = { panesWidth * (1f - minOf(shownFraction(), restingFraction)) }
        val widthPx = with(density) { panesWidth.toPx() }.coerceAtLeast(1f)
        val separatorInteractions = remember { MutableInteractionSource() }
        val dragState = rememberDraggableState { delta ->
            if (!dragging) {
                // The finger takes the separator from wherever it is, stopping any slide.
                dragFraction.floatValue = fraction.value
                dragging = true
                scope.launch { fraction.stop() }
            }
            val max = if (hasDetail) 1f else ListDetailConstants.MAX_RESTING_FRACTION
            dragFraction.floatValue = (dragFraction.floatValue + direction * delta / widthPx).coerceIn(ListDetailConstants.MIN_FRACTION, max)
        }

        // The list the navigation beside it opened stands in for a tab, and is drawn like one.
        val beside = LocalBesideNavigation.current
        val topLevel = framed && isTopLevelPage(listEntry.pageChrome?.key)
        val carded = topLevel && beside?.tinted == true
        // The bar spans both panes, so the navigation's shared colour follows whichever of them
        // has content scrolled under it. A new detail starts at its top.
        val listScroll = remember { PaneScrollOffset() }
        val detailScroll = remember { PaneScrollOffset() }
        val listArticle = remember { ArticleTopBarHost() }
        val detailKey = detailEntry?.contentKey
        val detailArticle = remember(detailKey) { detailKey?.let { ArticleTopBarHost() } }
        LaunchedEffect(detailKey) {
            detailScroll.offset = 0f
        }
        if (framed) {
            // A static pane keeps the bar as it is; only a pane that follows the scroll tints it.
            val listTints = listEntry.pageChrome?.topBarScrollMode != TopBarScrollMode.Static
            val detailTints = detailEntry?.pageChrome?.topBarScrollMode != TopBarScrollMode.Static
            FollowScrollWithFrameTint {
                val scrolledUnder = (listTints && listScroll.scrolledUnder) || (detailTints && detailScroll.scrolledUnder)
                if (scrolledUnder) FrameTint.Full else FrameTint.None
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .then(if (carded) Modifier.drawBehind { drawRect(beside.frameColor()) } else Modifier),
        ) {
            if (framed) {
                ListDetailTopBar(
                    listChrome = listEntry.pageChrome,
                    detailChrome = detailEntry?.pageChrome,
                    listArticle = listArticle,
                    detailArticle = detailArticle,
                    listWidth = listWidth,
                    onCloseList = {
                        closeGuard.cancel()
                        closeList()
                    },
                    showsBack = !topLevel,
                    // Standing in for the tab, its title grows or shrinks from the one it replaces.
                    listTitleModifier = if (topLevel) besideNavigationTitle() else Modifier,
                    containerColor = if (carded) Color.Transparent else MaterialTheme.colorScheme.surface,
                )
            }
            Row(
                Modifier
                    .weight(1f)
                    .then(if (carded) Modifier.clip(ContentCardShape).background(MaterialTheme.colorScheme.surface) else Modifier),
            ) {
                Box(Modifier.widthOf(listWidth).fillMaxHeight().nestedScroll(listScroll)) {
                    CompositionLocalProvider(
                        LocalPaneRole provides PaneRole.List,
                        LocalArticleTopBarHost provides if (framed) listArticle else LocalArticleTopBarHost.current,
                    ) {
                        listEntry.Content()
                    }
                }
                PaneSeparator(
                    interactions = separatorInteractions,
                    modifier = Modifier.draggable(
                        state = dragState,
                        orientation = Orientation.Horizontal,
                        interactionSource = separatorInteractions,
                        onDragStopped = {
                            if (dragging) {
                                fraction.snapTo(dragFraction.floatValue)
                                dragging = false
                            }
                            if (hasDetail && fraction.value > ListDetailConstants.POP_FRACTION) {
                                closeGuard.launch(slideToPop)
                            } else if (!closeGuard.isRunning) {
                                restingFraction = fraction.value.coerceIn(ListDetailConstants.MIN_FRACTION, ListDetailConstants.MAX_RESTING_FRACTION)
                                fraction.animateTo(restingFraction)
                            }
                        },
                    ),
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val detailShrink = detailShrink()
                            if (detailShrink <= 0f) return@graphicsLayer
                            val scale = 1f - (1f - ListDetailConstants.DETAIL_BACK_SCALE) * detailShrink
                            scaleX = scale
                            scaleY = scale
                            // Toward the list, after the finger.
                            translationX = -direction * ListDetailConstants.DETAIL_BACK_LEAN.toPx() * detailShrink
                            alpha = inPlaceAlpha.value
                            shape = RoundedCornerShape(ListDetailConstants.DETAIL_BACK_CORNER * detailShrink)
                            clip = true
                        }
                        .clipToBounds(),
                ) {
                    Box(
                        Modifier
                            .wrapContentWidth(Alignment.Start, unbounded = true)
                            .requiredWidthOf(detailWidth)
                            .fillMaxHeight()
                            .nestedScroll(detailScroll),
                    ) {
                        CompositionLocalProvider(LocalPaneRole provides PaneRole.Detail) {
                            AnimatedContent(
                                targetState = detailEntry,
                                contentKey = { entry -> entry?.contentKey },
                                transitionSpec = {
                                    val duration = (300 * motion.durationScale).roundToInt()
                                    (fadeIn(tween(duration)) + slideInVertically(tween(duration)) { it / 16 }) togetherWith
                                        fadeOut(tween(duration / 2))
                                },
                                label = "DetailPane",
                            ) { entry ->
                                if (entry != null) {
                                    // The entry leaving keeps a host of its own while it fades out.
                                    val article = if (entry.contentKey == detailKey && detailArticle != null) {
                                        detailArticle
                                    } else {
                                        remember { ArticleTopBarHost() }
                                    }
                                    CompositionLocalProvider(
                                        LocalArticleTopBarHost provides if (framed) article else LocalArticleTopBarHost.current,
                                    ) {
                                        entry.Content()
                                    }
                                } else {
                                    listEntry.metadata[ListDetailScene.DetailPlaceholderKey]?.invoke()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

