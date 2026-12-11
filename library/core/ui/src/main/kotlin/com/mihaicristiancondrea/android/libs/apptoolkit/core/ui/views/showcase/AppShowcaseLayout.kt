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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.showcase

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min

/**
 * A card's width for a row [available] wide: on a phone, most of the row so the next card peeks
 * in; wider, as many whole cards of at least 260 dp as fit.
 */
internal fun showcaseCardWidth(available: Dp, gap: Dp): Dp {
    if (available < 600.dp) return min(available * 0.86f, 360.dp)
    val columns = ((available + gap) / (260.dp + gap)).toInt().coerceAtLeast(1)
    return (available - gap * (columns - 1)) / columns
}
