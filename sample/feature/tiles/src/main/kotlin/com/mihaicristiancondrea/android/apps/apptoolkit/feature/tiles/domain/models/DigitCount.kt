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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * The digits of a text.
 *
 * @property counts How often each digit is there, from 0 to 9.
 */
data class DigitCount(val counts: ImmutableList<Int> = List(size = 10) { 0 }.toImmutableList()) {

    /** How many digits the text has. */
    val total: Int = counts.sum()

    /** How often each digit is there next to the most frequent one, from 0 to 1. */
    val shares: ImmutableList<Float> =
        counts.map { count -> count.toFloat() / counts.max().coerceAtLeast(minimumValue = 1) }.toImmutableList()
}
