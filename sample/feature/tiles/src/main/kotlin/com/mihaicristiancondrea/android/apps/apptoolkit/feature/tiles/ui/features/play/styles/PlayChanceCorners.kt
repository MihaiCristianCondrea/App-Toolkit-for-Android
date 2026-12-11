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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.play.styles

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * Computes the rounded corners for row [index] of [count] rows in the Play Chance card group,
 * rounding outer edges with [outer] and shared seams with [inner].
 */
internal fun chanceRowShape(
    index: Int,
    count: Int,
    outer: CornerBasedShape,
    inner: CornerBasedShape,
): RoundedCornerShape {
    val first = index == 0
    val last = index == count - 1
    return RoundedCornerShape(
        topStart = if (first) outer.topStart else inner.topStart,
        topEnd = if (first) outer.topEnd else inner.topEnd,
        bottomEnd = if (last) outer.bottomEnd else inner.bottomEnd,
        bottomStart = if (last) outer.bottomStart else inner.bottomStart,
    )
}

/**
 * Computes the rounded corners for a single cell at [index] inside the Coin and Dice pair row of
 * the Play Chance group, inheriting outer edges from [rowShape] and using [inner] along the seam.
 */
internal fun chancePairCellShape(
    index: Int,
    lastIndex: Int,
    rowShape: RoundedCornerShape,
    inner: CornerBasedShape,
): RoundedCornerShape = RoundedCornerShape(
    topStart = if (index == 0) rowShape.topStart else inner.topStart,
    topEnd = if (index == lastIndex) rowShape.topEnd else inner.topEnd,
    bottomEnd = if (index == lastIndex) rowShape.bottomEnd else inner.bottomEnd,
    bottomStart = if (index == 0) rowShape.bottomStart else inner.bottomStart,
)
