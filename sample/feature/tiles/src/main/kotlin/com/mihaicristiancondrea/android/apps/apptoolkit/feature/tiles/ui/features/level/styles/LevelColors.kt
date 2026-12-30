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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.styles

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The colours of the level's glasses. Each one goes from the accent's container to the accent while its
 * glass turns level, from 0 to 1.
 */
@Immutable
internal class LevelColors(
    private val container: Color,
    private val onContainer: Color,
    private val accent: Color,
    private val onAccent: Color,
) {
    fun face(level: Float): Color = lerp(container, accent, level)

    fun mark(level: Float): Color = lerp(onContainer.copy(alpha = 0.4f), onAccent.copy(alpha = 0.5f), level)

    fun bubble(level: Float): Color = lerp(accent, onAccent, level)

    /** The liquid that the bubble turns into while the phone stands up. */
    fun liquid(level: Float, standing: Float): Color =
        lerp(accent, lerp(onAccent, lerp(accent, onAccent, 0.2f), standing), level)

    fun liquidMark(): Color = onAccent.copy(alpha = 0.6f)

    /** The check, on the bubble or on the liquid. */
    fun check(standing: Float): Color = lerp(accent, onAccent, standing)
}
