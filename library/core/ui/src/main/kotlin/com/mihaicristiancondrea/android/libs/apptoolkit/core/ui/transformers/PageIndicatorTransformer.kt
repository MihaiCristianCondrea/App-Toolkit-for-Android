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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.transformers

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.getValue

/**
 * Converts [PagerState]'s nearest-page representation into a single continuous position across all pages.
 */
internal fun pageIndicatorPosition(
    currentPage: Int,
    offsetFraction: Float,
    pageCount: Int,
): Float {
    if (pageCount <= 0) return 0f

    return (currentPage + offsetFraction)
        .coerceIn(0f, (pageCount - 1).toFloat())
}

/**
 * Keeps the active page near the middle of the visible window so long carousels scroll smoothly.
 */
internal fun pageIndicatorWindowStart(
    position: Float,
    pageCount: Int,
    visibleDots: Int,
): Float {
    if (pageCount <= visibleDots) return 0f

    val centerOffset = (visibleDots - 1) / 2f
    val maximumStart = (pageCount - visibleDots).toFloat()

    return (position - centerOffset)
        .coerceIn(0f, maximumStart)
}
