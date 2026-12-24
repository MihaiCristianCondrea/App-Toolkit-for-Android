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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.models

internal data class BellWaveRingSpec(
    val outer: Boolean,
    val widthFraction: Float,
    val heightFraction: Float,
    val sweepAngle: Float,
    val staggerMs: Float,
    val attackMs: Float,
    val durationMs: Float,
    val finalDurationMs: Float,
    val peakAlpha: Float,
    val staticAlpha: Float,
    val startScale: Float,
    val endScale: Float,
    val startStrokeDp: Float,
    val staticStrokeDp: Float,
    val endStrokeDp: Float,
)
