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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.views

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.extensions.drawRulerStrip
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.mappers.unitsOn
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerGeometry
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.styles.RulerColors
import kotlin.math.abs

/**
 * The scales, flush with the screen's edges. Only they can be dragged: a press takes the scale under it
 * and the nearer of its lines, and keeps both until it is let go.
 *
 * @param pixelsPerMillimetre The screen's real scale, before the calibration.
 */
@Composable
internal fun RulerScales(
    state: RulerToolUiState,
    motion: RulerMotion,
    landscape: Boolean,
    pixelsPerMillimetre: Float,
    onEvent: (RulerToolEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestState by rememberUpdatedState(state)
    val latestEvent by rememberUpdatedState(onEvent)
    val scheme = MaterialTheme.colorScheme
    val imperial by animateColorAsState(
        targetValue = if (state.settings.synced) scheme.primary else scheme.tertiary,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "rulerInches",
    )
    val labelStyle = MaterialTheme.typography.titleMedium.copy(color = scheme.onSurface)
    val textMeasurer = rememberTextMeasurer(cacheSize = 64)
    val locale = LocalConfiguration.current.locales[0]
    val unitNames = stringResource(R.string.tool_ruler_unit_metric) to stringResource(R.string.tool_ruler_unit_imperial)

    Canvas(
        modifier = modifier.pointerInput(landscape) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val shown = latestState.shown
                val geometry = RulerGeometry(landscape, size.toSize(), back = if (shown.countFromEnd) 1f else 0f)
                val units = geometry.edgeAt(down.position, 88.dp.toPx())?.let(shown::unitsOn) ?: return@awaitEachGesture
                val pressed = geometry.fraction(down.position)
                val from = latestState.from(units)
                val to = latestState.to(units)
                val holdsStart = if (from == to) pressed < from else abs(pressed - from) < abs(pressed - to)
                fun move(position: Offset) {
                    val fraction = geometry.fraction(position)
                    val lines = latestState.lines(units)
                    latestEvent(
                        when {
                            !latestState.settings.advanced -> RulerToolEvent.MarkerMoved(units, fraction)
                            holdsStart -> RulerToolEvent.RangeChanged(units, fraction.coerceAtMost(lines.end), lines.end)
                            else -> RulerToolEvent.RangeChanged(units, lines.start, fraction.coerceAtLeast(lines.start))
                        },
                    )
                }
                move(down.position)
                drag(down.id) { change ->
                    move(change.position)
                    change.consume()
                }
            }
        },
    ) {
        val geometry = RulerGeometry(landscape, size, motion.back)
        val colors = RulerColors(marks = scheme.onSurface, strip = scheme.surfaceContainer, metric = scheme.primary, imperial = imperial)
        RulerEdge.entries.forEach { edge ->
            drawRulerStrip(edge, geometry, motion, pixelsPerMillimetre, unitNames, locale, colors, labelStyle, textMeasurer)
        }
    }
}
