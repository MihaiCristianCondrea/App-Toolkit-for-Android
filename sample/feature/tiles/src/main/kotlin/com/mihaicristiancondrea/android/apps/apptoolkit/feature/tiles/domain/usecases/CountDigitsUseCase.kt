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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.usecases

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.DigitCount
import kotlinx.collections.immutable.toImmutableList

/** Counts the digits of a text. */
class CountDigitsUseCase {
    /**
     * A digit of any script counts as the one it stands for, so `٣` is a 3. Signs that only contain
     * a number, such as `½` or `①`, are not digits.
     */
    operator fun invoke(text: String): DigitCount {
        val counts = IntArray(size = 10)
        text.codePoints().forEach { codePoint ->
            val digit = Character.digit(codePoint, 10)
            if (digit >= 0) counts[digit]++
        }
        return DigitCount(counts = counts.toList().toImmutableList())
    }
}
