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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.formatters.formatNumber
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.AmountParts
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.transformers.splitAmount

/**
 * The [total] as the language writes it, such as `15 digits`, taken apart so the number can be drawn
 * larger. Every translation starts with the number.
 */
@Composable
internal fun formatDigitTotal(total: Int): AmountParts =
    splitAmount(pluralStringResource(id = R.plurals.tool_digit_counter_digits, count = total, formatNumber(total)))
