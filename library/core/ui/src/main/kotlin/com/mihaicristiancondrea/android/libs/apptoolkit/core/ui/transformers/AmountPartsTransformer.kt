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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.TextDirectionConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.AmountParts

/** Splits a formatted [amount], such as `1.36 GB`, around its number. Text without a digit is all [AmountParts.number]. */
fun splitAmount(amount: String): AmountParts {
    val text = amount.filterNot { it in TextDirectionConstants.DIRECTION_MARKS }
    val first = text.indexOfFirst(Char::isDigit)
    if (first < 0) return AmountParts(before = "", number = text, after = "")
    val end = text.indexOfLast(Char::isDigit) + 1
    return AmountParts(before = text.take(first), number = text.substring(first, end), after = text.drop(end))
}
