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
package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerSettings
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerLines

/**
 * The ruler on screen: how it is set up and where the lines of each scale stand.
 *
 * @property scale Calibration applied to the display's reported pixels per millimetre.
 * @property metric The centimetres' lines, which synced scales share.
 * @property imperial The inches' lines while the scales are not synced.
 */
@Immutable
data class RulerToolUiState(
    val scale: Float = 1f,
    val settings: RulerSettings = RulerSettings(),
    val metric: RulerLines = RulerLines(marker = 0.52f, start = 0f, end = 0.5f),
    val imperial: RulerLines = RulerLines(marker = 0.68f, start = 0f, end = 0.35f),
    val saveFailed: Boolean = false,
) {
    /** The set-up on screen: the simple ruler shows both real scales, whatever the advanced one is set to. */
    val shown: RulerSettings get() = if (settings.advanced) settings else RulerSettings(synced = settings.synced)

    /** The calibration on screen, which only the advanced ruler follows. */
    val shownScale: Float get() = if (settings.advanced) scale else 1f

    /** The lines of the scale in [units]. */
    fun lines(units: RulerUnits): RulerLines = if (units == RulerUnits.Imperial && !settings.synced) imperial else metric

    /** Where the measurement of the scale in [units] starts. */
    fun from(units: RulerUnits): Float = if (settings.advanced) lines(units).start else 0f

    /** Where the measurement of the scale in [units] ends. */
    fun to(units: RulerUnits): Float = lines(units).let { if (settings.advanced) it.end else it.marker }
}
