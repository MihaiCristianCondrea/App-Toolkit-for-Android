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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.constants

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.models.BellImpact
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.models.BellWaveRingSpec

/** The bell's swing and the wave rings each impact sends out, timed to `bell_strike.mp3`. */
internal object BellStrikeConstants {
    val INNER_WAVE_RING = BellWaveRingSpec(
        outer = false,
        widthFraction = 182f / 236f,
        heightFraction = 120f / 176f,
        sweepAngle = 68f,
        staggerMs = 0f,
        attackMs = 26f,
        durationMs = 190f,
        finalDurationMs = 210f,
        peakAlpha = 0.80f,
        staticAlpha = 0.75f,
        startScale = 0.91f,
        endScale = 1.07f,
        startStrokeDp = 3.4f,
        staticStrokeDp = 3.2f,
        endStrokeDp = 2.0f,
    )

    val OUTER_WAVE_RING = BellWaveRingSpec(
        outer = true,
        widthFraction = 208f / 236f,
        heightFraction = 142f / 176f,
        sweepAngle = 80f,
        staggerMs = 48f,
        attackMs = 34f,
        durationMs = 220f,
        finalDurationMs = 294f,
        peakAlpha = 0.48f,
        staticAlpha = 0.45f,
        startScale = 0.93f,
        endScale = 1.09f,
        startStrokeDp = 2.6f,
        staticStrokeDp = 2.4f,
        endStrokeDp = 1.5f,
    )

    /** Outer ring draws first so the brighter inner wavefront stays sharp in front. */
    val WAVE_RINGS = listOf(OUTER_WAVE_RING, INNER_WAVE_RING)

    /** The dominant impacts in bell_strike.mp3, measured from the start of the edited recording. */
    val IMPACTS = listOf(
        BellImpact(6, 20f), BellImpact(100, -23f), BellImpact(240, 21f),
        BellImpact(380, -17f), BellImpact(540, 15f), BellImpact(840, -12f),
    )

    val SWING = listOf(BellImpact(0, 0f)) +
        IMPACTS.map { it.copy(timeMillis = it.timeMillis + 28) } +
        listOf(BellImpact(1000, 5f), BellImpact(1170, -2f), BellImpact(1500, 0f))
}
