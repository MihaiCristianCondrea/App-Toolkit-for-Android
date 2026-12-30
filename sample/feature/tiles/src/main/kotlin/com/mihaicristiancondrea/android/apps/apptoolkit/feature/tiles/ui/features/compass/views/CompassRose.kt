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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.views

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.CompassDialConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.styles.RoseColors
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.compassDirection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toolAccentOf
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.isDark
import kotlin.math.roundToInt

/**
 * The turning rose on its own. [face] draws its disc and [degreeLabels] its numbers; the Quick Tools
 * widget leaves both out, as the marketing kit's `compassRose(..., { labels: false, face: false })` does,
 * and lets the widget's shape show behind it.
 *
 * The rose turns the short way round: 359° to 1° is a 2° turn, not 358°.
 *
 * Without the degree numbers the rose is small: the cardinals shrink to their initials, as the
 * kit's do.
 */
@Composable
internal fun CompassRose(azimuth: Float, modifier: Modifier = Modifier, face: Boolean = true, degreeLabels: Boolean = true) {
    val heading = azimuth.roundToInt().mod(CompassDialConstants.FULL_TURN)
    val direction = compassDirection(azimuth = azimuth)
    val turnTracker = remember { floatArrayOf(azimuth) }
    val targetTurn = turnTracker[0] + ((azimuth - turnTracker[0]) % CompassDialConstants.FULL_TURN + 540f) % CompassDialConstants.FULL_TURN - 180f
    turnTracker[0] = targetTurn
    val rotationState = animateFloatAsState(
        targetValue = targetTurn,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "compass-rose",
    )
    val accentColors = ToolCardDefaults.colors(accent = toolAccentOf(toolId = ToolkitTileIds.COMPASS))
    val north = if (MaterialTheme.colorScheme.isDark()) Color(0xFFFFB88E) else Color(0xFFFF8B26)
    val colors = RoseColors(
        face = if (face) accentColors.accentContainer.copy(alpha = 0.1f).compositeOver(MaterialTheme.colorScheme.surfaceContainerLowest) else Color.Transparent,
        tick = MaterialTheme.colorScheme.onSurfaceVariant,
        majorTick = MaterialTheme.colorScheme.onSurface,
        north = north,
        pointerOutline = MaterialTheme.colorScheme.surfaceContainerLowest,
    )
    val names = CompassDialConstants.CARDINALS.map { stringResource(it) }.map { if (degreeLabels) it else it.take(1).uppercase() }
    val textMeasurer = rememberTextMeasurer()
    val appFont = MaterialTheme.typography.labelSmall
    val description = stringResource(R.string.tool_compass_heading_description, heading, direction)
    Spacer(
        modifier = modifier
            .semantics { contentDescription = description }
            .drawWithCache {
                val u = size.minDimension / 200f
                val centerX = size.width / 2f
                val centerY = size.height / 2f
                val top = centerY - 100f * u
                val numberStyle = appFont.copy(color = colors.tick, fontSize = (9f * u).toSp(), fontWeight = FontWeight.Medium)
                val measuredDegrees = if (degreeLabels) {
                    CompassDialConstants.DEGREE_LABELS.map { degrees -> degrees.toFloat() to textMeasurer.measure(degrees.toString(), numberStyle) }
                } else {
                    emptyList()
                }
                val measuredCardinals = names.mapIndexed { index, name ->
                    val style = appFont.copy(
                        color = if (index == 0) colors.north else colors.majorTick,
                        fontSize = (11f * u).toSp(),
                        fontWeight = FontWeight.Bold,
                    )
                    index * 90f to textMeasurer.measure(name, style)
                }
                val lubber = Path().apply {
                    moveTo(centerX, top)
                    lineTo(centerX + 5f * u, top + 9f * u)
                    lineTo(centerX - 5f * u, top + 9f * u)
                    close()
                }
                val pointer = Path().apply {
                    moveTo(centerX, top + 62f * u)
                    lineTo(centerX + 24f * u, top + 128f * u)
                    lineTo(centerX, top + 116f * u)
                    lineTo(centerX - 24f * u, top + 128f * u)
                    close()
                }
                val pointerStroke = Stroke(width = 2f * u, join = StrokeJoin.Round)
                onDrawBehind {
                    drawRose(
                        rotation = rotationState.value,
                        u = u,
                        top = top,
                        colors = colors,
                        measuredDegrees = measuredDegrees,
                        measuredCardinals = measuredCardinals,
                        lubber = lubber,
                        pointer = pointer,
                        pointerStroke = pointerStroke,
                    )
                }
            },
    )
}

/** The lubber mark and the pointer stay still: they are the phone. */
private fun DrawScope.drawRose(
    rotation: Float,
    u: Float,
    top: Float,
    colors: RoseColors,
    measuredDegrees: List<Pair<Float, TextLayoutResult>>,
    measuredCardinals: List<Pair<Float, TextLayoutResult>>,
    lubber: Path,
    pointer: Path,
    pointerStroke: Stroke,
) {
    if (colors.face != Color.Transparent) drawCircle(colors.face, radius = 98f * u)

    rotate(-rotation) {
        for (step in 0 until CompassDialConstants.FULL_TURN / 5) {
            val degrees = step * 5
            val length: Float
            val width: Float
            val color: Color
            when {
                degrees == 0 -> { length = 9f; width = 3f; color = colors.north }
                degrees % 30 == 0 -> { length = 9f; width = 2.2f; color = colors.majorTick }
                degrees % 10 == 0 -> { length = 6f; width = 1.2f; color = colors.tick.copy(alpha = 0.7f) }
                else -> { length = 4f; width = 0.8f; color = colors.tick.copy(alpha = 0.45f) }
            }
            rotate(degrees.toFloat()) {
                drawLine(
                    color = color,
                    start = Offset(center.x, top + 6f * u),
                    end = Offset(center.x, top + (6f + length) * u),
                    strokeWidth = width * u,
                    cap = StrokeCap.Round,
                )
            }
        }
        for ((degrees, layout) in measuredDegrees) {
            rotate(degrees) {
                drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, top + 19f * u))
            }
        }
        for ((degrees, layout) in measuredCardinals) {
            rotate(degrees) {
                drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, top + 34f * u))
            }
        }
    }

    drawPath(lubber, colors.north)
    drawPath(pointer, colors.majorTick)
    drawPath(pointer, colors.pointerOutline, style = pointerStroke)
}
