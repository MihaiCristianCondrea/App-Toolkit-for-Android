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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.roundToInt

/**
 * Lays out the ruler's panel and moves it between the simple ruler and the advanced one.
 *
 * Narrow, everything is in one column: the readings stand in the middle of the space the simple ruler
 * leaves, and go up to make room for the settings. [wide], the readings stand in the middle of the panel
 * and go under the mode, with the settings beside them.
 *
 * @param advanced How far the panel is from the simple ruler (0) to the advanced one (1), read while it
 * is laid out.
 */
@Composable
internal fun RulerPanelLayout(
    wide: Boolean,
    advanced: () -> Float,
    header: @Composable () -> Unit,
    mode: @Composable () -> Unit,
    readings: @Composable () -> Unit,
    settings: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(contents = listOf(header, mode, readings, settings), modifier = modifier) { slots, constraints ->
        val progress = advanced()
        val width = constraints.maxWidth
        val gap = (if (wide) 24.dp else 16.dp).roundToPx()
        val column = if (wide) minOf(340.dp.roundToPx(), width / 2) else width
        val beside = column + 48.dp.roundToPx()
        fun fixed(value: Int) = Constraints.fixedWidth(value.coerceAtLeast(0))

        val headerPart = slots[0].map { it.measure(fixed(width)) }
        val modePart = slots[1].map { it.measure(fixed(column)) }
        val readingsPart = slots[2].map { it.measure(Constraints(maxWidth = if (wide) lerp(width, column, progress) else width)) }
        val settingsPart = slots[3].map { it.measure(fixed(if (wide) width - beside else width)) }
        val modeTop = headerPart.sumOf { it.height } + gap
        val readingsTop = modeTop + modePart.sumOf { it.height } + gap
        val readingsHeight = readingsPart.sumOf { it.height }
        val readingsWidth = readingsPart.maxOfOrNull { it.width } ?: 0
        val settingsHeight = settingsPart.sumOf { it.height }
        val free = (constraints.minHeight - readingsTop - readingsHeight - if (wide) 0 else settingsHeight).coerceAtLeast(0)
        val above = (free / 2f * (1f - progress)).roundToInt()
        val content = if (wide) maxOf(readingsTop + readingsHeight, modeTop + settingsHeight) else readingsTop + readingsHeight + settingsHeight

        layout(width, maxOf(constraints.minHeight, content)) {
            headerPart.forEach { it.placeRelative(0, 0) }
            modePart.forEach { it.placeRelative(0, modeTop) }
            val readingsStart = if (wide) lerp((width - readingsWidth) / 2, 0, progress) else 0
            readingsPart.forEach { it.placeRelative(readingsStart, readingsTop + above) }
            settingsPart.forEach {
                if (wide) it.placeRelative(beside, modeTop) else it.placeRelative(0, readingsTop + 2 * above + readingsHeight)
            }
        }
    }
}
