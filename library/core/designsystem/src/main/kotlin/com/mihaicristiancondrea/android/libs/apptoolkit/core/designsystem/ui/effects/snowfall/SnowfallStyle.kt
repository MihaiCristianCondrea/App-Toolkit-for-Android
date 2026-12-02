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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.WeatherEffectsConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.snowfall

/**
 * Parameters passed to the AOSP Android 17 `snow_effect.agsl` shader by [snowfall] and
 * [SnowfallViewEffect].
 *
 * @property intensity Snow density passed to the shader's `intensity` uniform, from `0` (none) to
 * `1` (AOSP's default snowfall).
 * @property speed Multiplier applied to elapsed shader time on top of AOSP's base snow speed. `1`
 * matches Android OS timing.
 */
@Immutable
data class SnowfallStyle(
    val intensity: Float = 1f,
    val speed: Float = 1f,
) {
    init {
        require(intensity in 0f..1f) { "intensity must be between 0 and 1" }
        require(speed >= 0f) { "speed must not be negative" }
    }

    internal val hasSnow: Boolean
        get() = intensity > 0f

    internal val effectiveSpeed: Float
        get() = speed * WeatherEffectsConstants.AOSP_SNOW_BASE_SPEED
}
