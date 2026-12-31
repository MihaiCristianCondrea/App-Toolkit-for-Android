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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.isSystemAnimationDisabled
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalEntranceReplay
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalEntranceStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalInsideEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalScreenEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.EntranceConstants.SCALE_INITIAL_SCALE
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.EntranceConstants.SLIDE_INITIAL_SCALE
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.EntrancePlaybackConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.entrance.EntranceReplay
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.entrance.ScreenEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.states.VisibilityCascade
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Brings a composable into place as its screen is shown, in a cascade.
 *
 * Inside a `ScreenHost` the screen owns the cascade: elements wait until the screen settles, its
 * transition over, then arrive one after another in their order on screen. Give list items their
 * [index] and each waits [staggerDelay] per position after the first item shown, up to
 * [maxStaggeredItems] positions; leave it out and elements cascade in the order they appear. An
 * item a scroll brings into view enters at once, on the fast springs, outside the cascade. In a list
 * with [stillWhileScrolling] it is already in place.
 *
 * By default an element enters each time its screen is opened, and not on going back to it;
 * `LocalEntranceReplay` can replay it on every return (`EntranceReplay.EveryVisit`) or play it only
 * for the first copy of each screen in a run (`EntranceReplay.FirstVisit`). Returning from the
 * background, rotating or scrolling back within the visit never does.
 *
 * ```kotlin
 * LazyColumn {
 *     itemsIndexed(rows, key = { _, row -> row.id }) { index, row ->
 *         RowCard(row, modifier = Modifier.animateItem().animateVisibility(index = index))
 *     }
 * }
 * ```
 *
 * Outside a `ScreenHost` the element enters once, when it is first placed, in an app-wide cascade.
 * Either way the entrance starts on placement, so an item a lazy list composes ahead of time still
 * enters on screen. The motion follows `MaterialTheme.motionScheme`, its default spatial spring for
 * the movement and its slow effects spring for the fade, so the app's `MotionTempo` sets the pace.
 * It runs in the draw phase without recomposing. When animations are turned off system-wide, or
 * [style] is [EntranceStyle.None], the element appears at once.
 *
 * The entrance this element last played in is saved with it, so a configuration change or
 * scrolling an item back within the visit does not play it again.
 *
 * @param index The element's position in its list, which orders it within the cascade.
 * @param style How it enters; by default the app's [LocalEntranceStyle].
 * @param staggerDelay Delay added per position in the cascade, in milliseconds.
 * @param maxStaggeredItems Positions past this one wait no longer than it does.
 */
@Composable
fun Modifier.animateVisibility(
    index: Int? = null,
    style: EntranceStyle = LocalEntranceStyle.current,
    staggerDelay: Int = 50,
    maxStaggeredItems: Int = 16,
): Modifier {
    val entrance: ScreenEntrance? = LocalScreenEntrance.current
    val replay: EntranceReplay = if (entrance == null) EntranceReplay.OnOpen else LocalEntranceReplay.current
    val entranceId: Long = entrance?.id ?: EntrancePlaybackConstants.OUTSIDE_SCREEN
    var playedIn: Long by rememberSaveable { mutableLongStateOf(EntrancePlaybackConstants.NOT_PLAYED) }
    val context = LocalContext.current
    val animates: Boolean = remember {
        val due = when (replay) {
            EntranceReplay.EveryVisit -> playedIn != entranceId
            EntranceReplay.OnOpen -> playedIn == EntrancePlaybackConstants.NOT_PLAYED || playedIn < (entrance?.openedAt ?: EntrancePlaybackConstants.NOT_PLAYED)
            EntranceReplay.FirstVisit -> playedIn == EntrancePlaybackConstants.NOT_PLAYED && entrance?.firstInRun != false
        }
        due && style != EntranceStyle.None && !context.isSystemAnimationDisabled()
    }
    if (!animates) return this
    val motion = MaterialTheme.motionScheme
    val onStarted: () -> Unit = remember { { playedIn = entranceId } }
    return this then EntranceElement(
        visible = true,
        startHidden = true,
        cascade = CascadePosition(index, staggerDelay.toLong(), maxStaggeredItems),
        screen = entrance,
        style = style,
        spatialSpec = motion.defaultSpatialSpec(),
        effectsSpec = motion.slowEffectsSpec(),
        scrollSpatialSpec = motion.fastSpatialSpec(),
        scrollEffectsSpec = motion.fastEffectsSpec(),
        onStarted = onStarted,
    )
}

/**
 * The entrance a Toolkit component gives itself: [animateVisibility] in the screen's cascade,
 * unless the element is not part of a screen (outside a `ScreenHost`, or in a dialog, a sheet or a
 * popup, which draw in windows of their own), or it or an item around it already enters.
 */
@Composable
fun Modifier.componentEntrance(): Modifier {
    val entrance: ScreenEntrance = LocalScreenEntrance.current ?: return this
    if (LocalInsideEntrance.current) return this
    if (LocalView.current !== entrance.view) return this
    if (any { it is EntranceElement }) return this
    return animateVisibility()
}

/**
 * Shows the composable while [visible] and hides it otherwise, animating both ways with [style]'s
 * motion: an element that comes and goes, such as a filter's result or a hint. It keeps its place
 * in the layout while hidden, only drawn transparent; remove it from the layout with
 * `AnimatedVisibility` instead.
 */
@Composable
fun Modifier.animateVisibility(
    visible: Boolean,
    style: EntranceStyle = LocalEntranceStyle.current,
): Modifier {
    val context = LocalContext.current
    val still: Boolean = style == EntranceStyle.None || remember { context.isSystemAnimationDisabled() }
    val motion = MaterialTheme.motionScheme
    return this then EntranceElement(
        visible = visible,
        startHidden = !visible,
        cascade = null,
        screen = null,
        style = if (still) EntranceStyle.Fade else style,
        spatialSpec = if (still) snap() else motion.defaultSpatialSpec(),
        effectsSpec = if (still) snap() else motion.slowEffectsSpec(),
        scrollSpatialSpec = snap(),
        scrollEffectsSpec = snap(),
        onStarted = NoOp,
    )
}

private val NoOp: () -> Unit = {}

/** Where an entering element waits in the cascade; null enters as soon as it is placed. */
private data class CascadePosition(val index: Int?, val staggerDelayMillis: Long, val maxStaggeredItems: Int)

private data class EntranceElement(
    val visible: Boolean,
    val startHidden: Boolean,
    val cascade: CascadePosition?,
    val screen: ScreenEntrance?,
    val style: EntranceStyle,
    val spatialSpec: FiniteAnimationSpec<Float>,
    val effectsSpec: FiniteAnimationSpec<Float>,
    val scrollSpatialSpec: FiniteAnimationSpec<Float>,
    val scrollEffectsSpec: FiniteAnimationSpec<Float>,
    val onStarted: () -> Unit,
) : ModifierNodeElement<EntranceNode>() {
    override fun create() = EntranceNode(
        visible, startHidden, cascade, screen, style, spatialSpec, effectsSpec, scrollSpatialSpec, scrollEffectsSpec, onStarted,
    )

    override fun update(node: EntranceNode) = node.update(visible, style, spatialSpec, effectsSpec)

    override fun InspectorInfo.inspectableProperties() {
        name = "animateVisibility"
        properties["visible"] = visible
        properties["index"] = cascade?.index
        properties["style"] = style
    }
}

/**
 * Animates [effects] (the fade) and [spatial] (the slide or the scale) from 0, hidden, to 1, in
 * place. A cascaded element starts on its first placement outside lookahead; one that comes and
 * goes animates each time [visible] changes.
 */
private class EntranceNode(
    private var visible: Boolean,
    startHidden: Boolean,
    private val cascade: CascadePosition?,
    private val screen: ScreenEntrance?,
    private var style: EntranceStyle,
    private var spatialSpec: FiniteAnimationSpec<Float>,
    private var effectsSpec: FiniteAnimationSpec<Float>,
    private val scrollSpatialSpec: FiniteAnimationSpec<Float>,
    private val scrollEffectsSpec: FiniteAnimationSpec<Float>,
    private val onStarted: () -> Unit,
) : Modifier.Node(), LayoutModifierNode {

    private val effects = Animatable(if (startHidden) 0f else 1f)
    private val spatial = Animatable(if (startHidden) 0f else 1f)

    /** Whether the cascaded entrance is still to start, at the first placement. */
    private var awaitingPlacement: Boolean = startHidden && cascade != null

    /** Whether a scroll brought it into a list with [stillWhileScrolling], so it shows without an entrance. */
    private var inPlace: Boolean = false

    fun update(
        visible: Boolean,
        style: EntranceStyle,
        spatialSpec: FiniteAnimationSpec<Float>,
        effectsSpec: FiniteAnimationSpec<Float>,
    ) {
        this.style = style
        this.spatialSpec = spatialSpec
        this.effectsSpec = effectsSpec
        if (visible != this.visible) {
            this.visible = visible
            if (isAttached) animateTo(if (visible) 1f else 0f)
        }
    }

    /**
     * A node detached halfway through its entrance, as a list item or a pager page scrolled away
     * and back, or one a slide between pages only passed, lost its animation with its coroutines and
     * would keep the frame it stopped on: often invisible, so a whole page of a list stayed empty.
     * Back on screen it enters again, in the cascade when it has a place in one.
     */
    override fun onAttach() {
        if (!visible || awaitingPlacement) return
        if (effects.value >= 1f && spatial.value >= 1f) return
        if (cascade != null) awaitingPlacement = true else animateTo(1f)
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        val lookingAhead = isLookingAhead
        val distance = 32.dp.toPx()
        return layout(placeable.width, placeable.height) {
            if (awaitingPlacement && !lookingAhead) {
                awaitingPlacement = false
                enter()
            }
            placeable.placeWithLayer(0, 0) { draw(distance) }
        }
    }

    /**
     * - A row a scroll or fling brings in enters at once, on the fast springs, outside the cascade:
     *   in a fast fling rows stream in every frame, and as one growing wave each waited longer than
     *   the last on the slow fade, so the list stayed half-faded behind the scroll.
     * - An element takes its place in the cascade on placement, so the elements a screen opens with
     *   keep their order however long the screen takes to settle.
     * - An element is marked as it starts, so one that leaves halfway through comes back whole
     *   rather than playing again.
     */
    private fun enter() {
        val position = cascade ?: return
        val list = findNearestAncestor(StillWhileScrollingNode::class) as? StillWhileScrollingNode
        if (list?.isScrolling == true) {
            inPlace = true
            onStarted()
            return
        }
        if (screen != null && screen.settled && screen.isScrolling()) {
            onStarted()
            coroutineScope.launch { effects.animateTo(1f, scrollEffectsSpec) }
            coroutineScope.launch { spatial.animateTo(1f, scrollSpatialSpec) }
            return
        }
        val wait: Long = (screen?.cascade ?: VisibilityCascade.Shared).delayMillisFor(
            index = position.index,
            staggerDelayMillis = position.staggerDelayMillis,
            maxStaggeredItems = position.maxStaggeredItems,
        )
        coroutineScope.launch {
            if (screen != null) snapshotFlow { screen.settled }.first { it }
            delay(wait.milliseconds)
            onStarted()
            animateTo(1f)
        }
    }

    private fun animateTo(target: Float) {
        coroutineScope.launch { effects.animateTo(target, effectsSpec) }
        coroutineScope.launch { spatial.animateTo(target, spatialSpec) }
    }

    private fun GraphicsLayerScope.draw(distance: Float) {
        if (inPlace) return
        alpha = effects.value.coerceIn(0f, 1f)
        when (style) {
            EntranceStyle.Slide -> {
                translationY = (1f - spatial.value) * distance
                val scale = SLIDE_INITIAL_SCALE + (1f - SLIDE_INITIAL_SCALE) * spatial.value
                scaleX = scale
                scaleY = scale
            }
            EntranceStyle.Scale -> {
                val scale = SCALE_INITIAL_SCALE + (1f - SCALE_INITIAL_SCALE) * spatial.value
                scaleX = scale
                scaleY = scale
            }
            EntranceStyle.Fade, EntranceStyle.None -> Unit
        }
    }
}
