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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

/**
 * The ruler and protractor previews, drawn on the 180 x 104 grid of the marketing kit's widgets
 * (marketing/ui/src/screens/numbers.js), in the primary colour.
 */
@Composable
internal fun MeasureFace(protractor: Boolean, angle: Float = 45f) {
    val color = MaterialTheme.colorScheme.primary
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelMedium.copy(color = color, fontWeight = FontWeight.Medium)
    Canvas(Modifier.fillMaxWidth().height(104.dp)) {
        // One unit of the 180 x 104 drawing, centred and at most 200 dp wide.
        val u = minOf(size.width, 200.dp.toPx()) / 180f
        val left = (size.width - 180f * u) / 2f
        val top = (size.height - 104f * u) / 2f
        fun p(x: Float, y: Float) = Offset(left + x * u, top + y * u)
        if (protractor) {
            drawArc(color.copy(alpha = .12f), 180f, 180f, true, p(20f, 20f), Size(140f * u, 140f * u))
            for (i in 0..18) {
                val r = i * Math.PI / 18
                val inner = if (i % 3 == 0) 57f else 63f
                drawLine(color, p(90f + 70f * cos(r).toFloat(), 90f - 70f * sin(r).toFloat()), p(90f + inner * cos(r).toFloat(), 90f - inner * sin(r).toFloat()), (if (i % 3 == 0) 2f else 1f) * u)
            }
            val radians = Math.toRadians(angle.coerceIn(0f, 180f).toDouble())
            val arm = Path().apply {
                moveTo(p(155f, 90f).x, p(155f, 90f).y)
                lineTo(p(90f, 90f).x, p(90f, 90f).y)
                val end = p(90f + 65f * cos(radians).toFloat(), 90f - 65f * sin(radians).toFloat())
                lineTo(end.x, end.y)
            }
            drawPath(arm, color, style = Stroke(3f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(color, 4f * u, p(90f, 90f))
        } else {
            drawRoundRect(color.copy(alpha = .12f), topLeft = p(10f, 18f), size = Size(160f * u, 68f * u), cornerRadius = CornerRadius(12f * u))
            for (i in 0..20) {
                val x = 20f + i * 7f
                drawLine(color, p(x, 18f), p(x, if (i % 5 == 0) 42f else 30f), (if (i % 5 == 0) 2f else 1f) * u)
                if (i % 5 == 0) {
                    val text = textMeasurer.measure((i / 5).toString(), labelStyle)
                    drawText(text, topLeft = p(x, 65f) - Offset(text.size.width / 2f, text.size.height / 2f))
                }
            }
        }
    }
}
