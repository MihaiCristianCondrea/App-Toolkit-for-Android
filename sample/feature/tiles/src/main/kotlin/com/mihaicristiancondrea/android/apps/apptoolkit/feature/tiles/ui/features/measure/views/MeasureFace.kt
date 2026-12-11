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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.views

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws the Ruler or Protractor preview graphic on a centered 180 by 104 logical grid capped at
 * 200 dp wide in the card's [color], matching the Measure overview widgets in
 * `marketing/ui/src/screens/numbers.js`.
 */
@Composable
internal fun MeasureFace(
    protractor: Boolean,
    color: Color,
    angle: Float = 45f,
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelMedium.copy(
        color = color,
        fontWeight = FontWeight.Medium,
    )
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(height = 104.dp),
    ) {
        val unit = minOf(size.width, 200.dp.toPx()) / 180f
        val left = (size.width - 180f * unit) / 2f
        val top = (size.height - 104f * unit) / 2f
        fun point(x: Float, y: Float) = Offset(x = left + x * unit, y = top + y * unit)

        if (protractor) {
            drawArc(
                color = color.copy(alpha = 0.12f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = point(x = 20f, y = 20f),
                size = Size(width = 140f * unit, height = 140f * unit),
            )
            for (i in 0..18) {
                val radians = i * Math.PI / 18
                val inner = if (i % 3 == 0) 57f else 63f
                drawLine(
                    color = color,
                    start = point(
                        x = 90f + 70f * cos(radians).toFloat(),
                        y = 90f - 70f * sin(radians).toFloat(),
                    ),
                    end = point(
                        x = 90f + inner * cos(radians).toFloat(),
                        y = 90f - inner * sin(radians).toFloat(),
                    ),
                    strokeWidth = (if (i % 3 == 0) 2f else 1f) * unit,
                )
            }
            val radians = Math.toRadians(angle.coerceIn(minimumValue = 0f, maximumValue = 180f).toDouble())
            val arm = Path().apply {
                val base = point(x = 155f, y = 90f)
                val center = point(x = 90f, y = 90f)
                val end = point(
                    x = 90f + 65f * cos(radians).toFloat(),
                    y = 90f - 65f * sin(radians).toFloat(),
                )
                moveTo(x = base.x, y = base.y)
                lineTo(x = center.x, y = center.y)
                lineTo(x = end.x, y = end.y)
            }
            drawPath(
                path = arm,
                color = color,
                style = Stroke(width = 3f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawCircle(
                color = color,
                radius = 4f * unit,
                center = point(x = 90f, y = 90f),
            )
        } else {
            drawRoundRect(
                color = color.copy(alpha = 0.12f),
                topLeft = point(x = 10f, y = 18f),
                size = Size(width = 160f * unit, height = 68f * unit),
                cornerRadius = CornerRadius(x = 12f * unit),
            )
            for (i in 0..20) {
                val x = 20f + i * 7f
                drawLine(
                    color = color,
                    start = point(x = x, y = 18f),
                    end = point(x = x, y = if (i % 5 == 0) 42f else 30f),
                    strokeWidth = (if (i % 5 == 0) 2f else 1f) * unit,
                )
                if (i % 5 == 0) {
                    val text = textMeasurer.measure(text = (i / 5).toString(), style = labelStyle)
                    drawText(
                        textLayoutResult = text,
                        topLeft = point(x = x, y = 65f) - Offset(
                            x = text.size.width / 2f,
                            y = text.size.height / 2f,
                        ),
                    )
                }
            }
        }
    }
}
