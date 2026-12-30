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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.wheel.transformers

/**
 * Which of the wheel's three colours, 0 to 2, fills the slice at [index] of [count].
 *
 * The colours repeat in order. When that would give the last slice the first one's colour, which it
 * touches, it takes the second colour instead.
 */
internal fun wheelSliceColor(index: Int, count: Int): Int =
    if (count > 1 && index == count - 1 && count % 3 == 1) 1 else index % 3
