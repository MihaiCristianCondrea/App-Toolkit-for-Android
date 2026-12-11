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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.randomnumber.validators

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.transformers.toToolLongOrNull

/**
 * The range the random number tool draws from, or null when [minimum] or [maximum] is not a
 * localized whole number that fits a [Long], or [minimum] is greater than [maximum]. Equal bounds
 * are a valid one-number range.
 */
internal fun randomNumberRangeOrNull(minimum: String, maximum: String): LongRange? {
    val lowest: Long = toToolLongOrNull(input = minimum) ?: return null
    val highest: Long = toToolLongOrNull(input = maximum) ?: return null
    return (lowest..highest).takeIf { lowest <= highest }
}
