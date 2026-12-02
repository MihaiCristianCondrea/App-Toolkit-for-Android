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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.rainfall

/**
 * Parameters passed to the AOSP Android 17 `rain_shower_layer.agsl` shader by [rainfall] and
 * [RainfallViewEffect].
 *
 * @property intensity Rain density passed to the shader's `intensity` uniform, from `0` (none) to
 * `1` (AOSP's default downpour).
 * @property speed Multiplier applied to elapsed shader time. `1` matches Android OS timing.
 */
@Immutable
data class RainfallStyle(
    val intensity: Float = 1f,
    val speed: Float = 1f,
) {
    init {
        require(intensity in 0f..1f) { "intensity must be between 0 and 1" }
        require(speed >= 0f) { "speed must not be negative" }
    }

    internal val hasRain: Boolean
        get() = intensity > 0f
}
