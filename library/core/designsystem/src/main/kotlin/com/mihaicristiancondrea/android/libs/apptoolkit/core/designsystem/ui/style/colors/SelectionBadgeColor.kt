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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.style.colors

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * The disc behind the selection check: [primary] taken most of the way to black or to white,
 * whichever contrasts more with it, so the check drawn in [primary] on top always shows.
 */
internal fun selectionBadgeColor(primary: Color): Color {
    val deep = lerp(primary, Color.Black, BADGE_DEEP_FRACTION)
    val pale = lerp(primary, Color.White, BADGE_PALE_FRACTION)
    return if (contrast(deep, primary) >= contrast(pale, primary)) deep else pale
}

private fun contrast(first: Color, second: Color): Float {
    val lighter = maxOf(first.luminance(), second.luminance())
    val darker = minOf(first.luminance(), second.luminance())
    return (lighter + 0.05f) / (darker + 0.05f)
}

private const val BADGE_DEEP_FRACTION: Float = 0.72f
private const val BADGE_PALE_FRACTION: Float = 0.8f
