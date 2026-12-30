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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.extensions.drawBand
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.extensions.drawReadingLine
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.extensions.drawScale
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.extensions.drawStrip
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.mappers.rulerScales
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerGeometry
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.styles.RulerColors
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import kotlin.math.abs

/**
 * A ruler at the screen's real scale, drawn flush with the screen's edges so an object can be laid
 * against the bezel.
 *
 * It follows the display: the scales run down the long side in portrait and along it in landscape,
 * and their spacing comes from the display's physical pixel density on that axis, corrected by the
 * user's calibration. By default centimetres run along one edge and inches along the other.
 *
 * The simple ruler is only the ruler and a reading: drag anywhere to measure from zero. The advanced
 * ruler adds a measurement range between two handles and the settings that change the scales: which
 * units, which edge, where zero is, how fine the inch steps are, and the calibration.
 */
@Composable
fun RulerTool(
    state: RulerToolUiState,
    onEvent: (RulerToolEvent) -> Unit,
    onClose: () -> Unit = {},
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        FullScreenRulerWindow()
        val latestState by rememberUpdatedState(state)
        val latestEvent by rememberUpdatedState(onEvent)
        val density = LocalDensity.current
        val metrics = LocalView.current.resources.displayMetrics
        val settings = state.settings
        val textMeasurer = rememberTextMeasurer()
        val colors = RulerColors(
            line = MaterialTheme.colorScheme.onSurface,
            marker = MaterialTheme.colorScheme.primary,
            strip = MaterialTheme.colorScheme.surfaceContainerLow,
        )
        val labelStyle = MaterialTheme.typography.labelMedium

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            val landscape = maxWidth > maxHeight
            fun dpiOf(value: Float) = value.takeIf { it.isFinite() && it > 0f } ?: (density.density * 160f)
            val pixelsPerMillimetre = dpiOf(if (landscape) metrics.xdpi else metrics.ydpi) / 25.4f * state.scale
            val lengthPx = with(density) { (if (landscape) maxWidth else maxHeight).toPx() }
            val scales = rulerScales(settings)
            val geometry = RulerGeometry(landscape, settings.countFromEnd, lengthPx)

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(landscape, settings.countFromEnd, settings.advanced, lengthPx) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            val current = latestState
                            val startHandle = abs(geometry.fraction(down.position) - current.start) <
                                abs(geometry.fraction(down.position) - current.end)
                            fun move(position: Offset) {
                                val fraction = geometry.fraction(position)
                                val now = latestState
                                when {
                                    !now.settings.advanced -> latestEvent(RulerToolEvent.MarkerMoved(fraction))
                                    startHandle -> latestEvent(RulerToolEvent.RangeChanged(fraction.coerceAtMost(now.end), now.end))
                                    else -> latestEvent(RulerToolEvent.RangeChanged(now.start, fraction.coerceAtLeast(now.start)))
                                }
                            }
                            move(down.position)
                            drag(down.id) { change ->
                                move(change.position)
                                change.consume()
                            }
                        }
                    },
            ) {
                val thickness = 64.dp.toPx()
                for ((_, edge) in scales) {
                    drawStrip(edge, geometry, thickness, colors.strip)
                }
                if (settings.advanced) {
                    val from = geometry.along(state.start)
                    val to = geometry.along(state.end)
                    drawBand(geometry, minOf(from, to), maxOf(from, to), colors.marker.copy(alpha = 0.14f))
                    drawReadingLine(geometry, from, colors.marker, 3.dp.toPx())
                    drawReadingLine(geometry, to, colors.marker, 3.dp.toPx())
                } else {
                    val zero = geometry.along(0f)
                    val marker = geometry.along(state.marker)
                    drawBand(geometry, minOf(zero, marker), maxOf(zero, marker), colors.marker.copy(alpha = 0.08f))
                    drawReadingLine(geometry, marker, colors.marker, 2.dp.toPx())
                }
                for ((units, edge) in scales) {
                    drawScale(
                        units = units,
                        edge = edge,
                        geometry = geometry,
                        pixelsPerMillimetre = pixelsPerMillimetre,
                        inchDivisions = settings.inchDivisions,
                        color = colors.line,
                        labelStyle = labelStyle.copy(color = colors.line),
                        textMeasurer = textMeasurer,
                    )
                }
            }

            val reading = (if (settings.advanced) state.end - state.start else state.marker) * lengthPx / pixelsPerMillimetre
            val edges = scales.map { it.second }.toSet()
            val inset = Modifier.padding(
                start = if (!landscape && RulerEdge.Start in edges) 64.dp else MaterialTheme.spacing.none,
                end = if (!landscape && RulerEdge.End in edges) 64.dp else MaterialTheme.spacing.none,
                top = if (landscape && RulerEdge.Start in edges) 64.dp else MaterialTheme.spacing.none,
                bottom = if (landscape && RulerEdge.End in edges) 64.dp else MaterialTheme.spacing.none,
            )
            Box(Modifier.fillMaxSize().then(inset).safeDrawingPadding()) {
                RulerPanel(state, reading, landscape, onEvent, onClose)
            }
        }
    }
}
