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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather

import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.WeatherEffectsConstants

/**
 * Computes AOSP's `GraphicsUtils.computeDefaultGridSize` scale factor so weather density and
 * proportions match Android OS across phones, foldables, and tablets.
 */
internal fun computeAospWeatherGridScale(widthPx: Float, density: Float): Float {
    if ((widthPx <= 0f) || (density <= 0f)) return 1f
    val displayWidthDp: Float = widthPx / density
    val adjustedScale: Float = when {
        displayWidthDp < WeatherEffectsConstants.COMPACT_WIDTH_BREAKPOINT_DP -> 1f
        displayWidthDp < WeatherEffectsConstants.MEDIUM_WIDTH_BREAKPOINT_DP -> 0.9f
        else -> 0.8f
    }
    return adjustedScale * displayWidthDp / WeatherEffectsConstants.AOSP_DEFAULT_WIDTH_DP
}

/**
 * Computes AOSP's `GraphicsUtils.getAspectRatio` (`width / height`), or `-1f` for empty bounds.
 */
internal fun computeAospWeatherAspectRatio(widthPx: Float, heightPx: Float): Float =
    if ((widthPx <= 0f) || (heightPx <= 0f)) -1f else widthPx / heightPx

/**
 * Advances shader time in seconds, clamped per frame so returning from background does not jump.
 */
internal fun advanceAospWeatherTimeSeconds(
    currentSeconds: Float,
    deltaNanos: Long,
    speed: Float,
): Float {
    if ((deltaNanos <= 0L) || (speed <= 0f)) return currentSeconds
    val deltaSeconds: Float = (deltaNanos / 1_000_000_000f)
        .coerceAtMost(maximumValue = WeatherEffectsConstants.MAX_FRAME_DELTA_SECONDS)
    return currentSeconds + deltaSeconds * speed
}
