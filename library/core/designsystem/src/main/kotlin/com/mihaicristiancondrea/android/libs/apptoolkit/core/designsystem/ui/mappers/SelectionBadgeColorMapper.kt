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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.mappers

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.SelectionBadgeConstants.DEEP_FRACTION
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.SelectionBadgeConstants.PALE_FRACTION

/**
 * Maps a swatch color to a light or dark badge color that contrasts with its check mark.
 */
internal fun Color.toSelectionBadgeColor(): Color {
    val deep = lerp(this, Color.Black, DEEP_FRACTION)
    val pale = lerp(this, Color.White, PALE_FRACTION)
    return if (contrast(deep, this) >= contrast(pale, this)) deep else pale
}

private fun contrast(first: Color, second: Color): Float {
    val lighter = maxOf(first.luminance(), second.luminance())
    val darker = minOf(first.luminance(), second.luminance())
    return (lighter + 0.05f) / (darker + 0.05f)
}
