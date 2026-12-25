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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions

import android.icu.util.Calendar
import java.time.DayOfWeek
import java.util.Locale

/** The days in the order this language's region starts a week. */
val Locale.weekDays: List<DayOfWeek>
    get() {
        val firstDay = DayOfWeek.SUNDAY.plus(Calendar.getInstance(this).firstDayOfWeek - 1L)
        return DayOfWeek.entries.indices.map { firstDay.plus(it.toLong()) }
    }
