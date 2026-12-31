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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models

import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerEdge
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits

/**
 * Everything that moves on the ruler. The drawing and the layout read it while it runs, so a change
 * moves every part of the ruler without composing it again.
 *
 * @property back How far zero is from the start of the ruler (0) to its end (1).
 * @property scale The calibration.
 * @property advanced How far the panel is from the simple ruler (0) to the advanced one (1).
 * @property range How visible the line at the start of the measurement is: the simple ruler has none.
 * @property sixteenths How far the marks of 1/16 inch are out.
 * @property thirtySeconds How far the marks of 1/32 inch are out.
 * @property readingInches How far the first reading is from centimetres (0) to inches (1).
 */
@Stable
internal class RulerMotion(
    private val start: RulerStripMotion,
    private val end: RulerStripMotion,
    private val metric: RulerLinesMotion,
    private val imperial: RulerLinesMotion,
    back: State<Float>,
    scale: State<Float>,
    advanced: State<Float>,
    range: State<Float>,
    sixteenths: State<Float>,
    thirtySeconds: State<Float>,
    readingInches: State<Float>,
) {
    val back: Float by back
    val scale: Float by scale
    val advanced: Float by advanced
    val range: Float by range
    val sixteenths: Float by sixteenths
    val thirtySeconds: Float by thirtySeconds
    val readingInches: Float by readingInches

    fun strip(edge: RulerEdge): RulerStripMotion = if (edge == RulerEdge.Start) start else end

    fun lines(units: RulerUnits): RulerLinesMotion = if (units == RulerUnits.Imperial) imperial else metric
}
