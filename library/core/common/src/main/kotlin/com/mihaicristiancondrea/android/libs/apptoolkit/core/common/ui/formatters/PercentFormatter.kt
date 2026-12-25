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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.formatters

import java.text.NumberFormat
import java.util.Locale

/** [percent] with the digits, sign, spacing and order of [locale], such as `42%`, `42 %` or `%42`. */
fun formatPercent(percent: Int, locale: Locale): String =
    NumberFormat.getPercentInstance(locale).format(percent / 100.0)

/**
 * A share from 0 to 1 as a percentage: whole from 1% up and one decimal below it, so a part that holds
 * something never reads as 0%. Anything under 0.1% shows as `<0.1%`.
 */
fun formatShare(share: Float, locale: Locale): String {
    val format = NumberFormat.getPercentInstance(locale)
    if (share <= 0f || share >= 0.01f) return format.format(share)
    format.minimumFractionDigits = 1
    return if (share < 0.001f) "<${format.format(0.001)}" else format.format(share)
}
