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

import android.icu.text.DisplayContext
import android.icu.text.RelativeDateTimeFormatter
import android.icu.util.ULocale
import android.text.format.DateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * [date] as a heading, such as `Today`, `Yesterday`, `Mon, Dec 21` or, in another year than [today],
 * `Dec 21, 2025`. Every word and the order of the parts come from [locale].
 */
fun formatRelativeDate(date: LocalDate, today: LocalDate, locale: Locale): String = when (date) {
    today -> formatDay(direction = RelativeDateTimeFormatter.Direction.THIS, locale = locale)
    today.minusDays(1) -> formatDay(direction = RelativeDateTimeFormatter.Direction.LAST, locale = locale)
    else -> {
        val skeleton = if (date.year == today.year) "EEEMMMd" else "yMMMd"
        date.format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale))
    }
}

/** The word for this day or the last one, written as at the start of a sentence. */
private fun formatDay(direction: RelativeDateTimeFormatter.Direction, locale: Locale): String =
    RelativeDateTimeFormatter.getInstance(
        ULocale.forLocale(locale),
        null,
        RelativeDateTimeFormatter.Style.LONG,
        DisplayContext.CAPITALIZATION_FOR_BEGINNING_OF_SENTENCE,
    ).format(direction, RelativeDateTimeFormatter.AbsoluteUnit.DAY)
