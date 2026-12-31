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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.extensions

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.extensions.drawLineAround
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerGeometry
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerLabel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerMark
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.styles.RulerColors
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.formatters.formatNumber
import java.util.Locale

/**
 * The scale on [edge], as far out of its edge and as far between the units as [motion] has it: its
 * measurement, its lines, its marks and its numbers, which come in last.
 *
 * It counts from its zero to both sides, so while zero moves from one end to the other, the numbers run
 * in behind it. The lines end with the scale and leave a gap around a number.
 *
 * @param pixelsPerMillimetre The screen's real scale, before the calibration.
 * @param unitNames The names of centimetres and inches, one of which stands at zero.
 * @param locale The app's language, whose digits the scale is written in.
 */
internal fun DrawScope.drawRulerStrip(
    edge: RulerEdge,
    geometry: RulerGeometry,
    motion: RulerMotion,
    pixelsPerMillimetre: Float,
    unitNames: Pair<String, String>,
    locale: Locale,
    colors: RulerColors,
    labelStyle: TextStyle,
    textMeasurer: TextMeasurer,
) {
    val open = motion.strip(edge).open
    if (open < 0.002f) return
    val inches = motion.strip(edge).inches
    val reach = 88.dp.toPx() * open
    val zero = geometry.zero
    val perNumber = (pixelsPerMillimetre * motion.scale * lerp(10f, 25.4f, inches)).coerceAtLeast(1f)
    val color = lerp(colors.metric, colors.imperial, inches.coerceIn(0f, 1f))
    val marks = rulerMarks(inches, motion.sixteenths, motion.thirtySeconds)
    val labels = mutableListOf<RulerLabel>()

    fun label(text: String, position: Float, alpha: Float) {
        if (alpha <= 0f) return
        val layout = textMeasurer.measure(text, labelStyle, maxLines = 1)
        val centre = geometry.point(position, 60.dp.toPx() * open, edge)
        val margin = 2.dp.toPx()
        val topLeft = Offset(
            x = (centre.x - layout.size.width / 2f).coerceIn(margin, (size.width - layout.size.width - margin).coerceAtLeast(margin)),
            y = (centre.y - layout.size.height / 2f).coerceIn(0f, (size.height - layout.size.height).coerceAtLeast(0f)),
        )
        labels += RulerLabel(layout, topLeft, alpha.coerceAtMost(1f))
    }

    fun mark(position: Float, length: Dp, width: Dp) {
        if (position !in 0f..geometry.length) return
        drawLine(colors.marks, geometry.point(position, 0f, edge), geometry.point(position, length.toPx() * open, edge), width.toPx())
    }

    label(unitNames.first, zero, 1f - inches * 2f)
    label(unitNames.second, zero, inches * 2f - 1f)
    for (way in intArrayOf(1, -1)) {
        val room = if (way > 0) geometry.length - zero else zero
        for (number in 1..(room / perNumber).toInt()) {
            label(formatNumber(number, locale), zero + way * number * perNumber, (room - number * perNumber) / 8.dp.toPx())
        }
    }

    val lines = motion.lines(RulerUnits.Metric)
    val inchLines = motion.lines(RulerUnits.Imperial)
    val from = geometry.along(lerp(lines.from, inchLines.from, inches))
    val to = geometry.along(lerp(lines.to, inchLines.to, inches))
    val strip = geometry.part(0f, geometry.length, reach, edge)
    val measured = geometry.part(from, to, reach, edge)
    drawRect(colors.strip, strip.topLeft, strip.size)
    drawRect(color, measured.topLeft, measured.size, alpha = 0.16f)
    val obstacles = labels.map(RulerLabel::bounds)
    drawLineAround(obstacles, color, geometry.point(from, 0f, edge), geometry.point(from, reach, edge), 3.dp.toPx(), alpha = motion.range.coerceIn(0f, 1f))
    drawLineAround(obstacles, color, geometry.point(to, 0f, edge), geometry.point(to, reach, edge), 3.dp.toPx())

    mark(zero, 40.dp, 1.5.dp)
    for (way in intArrayOf(1, -1)) {
        val room = if (way > 0) geometry.length - zero else zero
        for (number in 0..(room / perNumber).toInt()) {
            if (number > 0) mark(zero + way * number * perNumber, 40.dp, 1.5.dp)
            if (room > 0f) marks.forEach { mark(zero + way * (number + it.place) * perNumber, it.length, 1.dp) }
        }
    }
    val shown = ((open - 0.4f) / 0.5f).coerceIn(0f, 1f)
    if (shown > 0f) labels.forEach { drawText(it.layout, topLeft = it.topLeft, alpha = it.alpha * shown) }
}

/**
 * The marks after a number, while a scale is [inches] of the way from centimetres to inches: the tenths
 * go back into the edge before the inch steps come out of it. The finest steps come and go with their
 * setting.
 */
private fun rulerMarks(inches: Float, sixteenths: Float, thirtySeconds: Float): List<RulerMark> {
    val tenths = (1f - inches / 0.6f).coerceIn(0f, 1f)
    val steps = ((inches - 0.4f) / 0.6f).coerceIn(0f, 1f)
    return buildList {
        add(RulerMark(0.5f, lerp(28.dp, 31.dp, inches)))
        if (tenths > 0f) for (tenth in 1..9) if (tenth != 5) add(RulerMark(tenth / 10f, 17.dp * tenths))
        if (steps > 0f) for (step in 1..31) {
            val length = when {
                step == 16 -> 0.dp
                step % 8 == 0 -> 24.dp
                step % 4 == 0 -> 18.dp
                step % 2 == 0 -> 13.dp * sixteenths
                else -> 13.dp * thirtySeconds
            } * steps
            if (length > 0.5.dp) add(RulerMark(step / 32f, length))
        }
    }
}
