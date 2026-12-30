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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.formatters

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.formatters.formatNumber

/**
 * [number], rounded to a whole one, with the digits and separators of the app's language, such as
 * `1,204` or `1.204`.
 *
 * A text on a screen never takes `Locale.getDefault()`, which `NumberFormat` uses on its own: before
 * Android 13 it goes back to the phone's language when a screen from outside the app opens, such as
 * an ad.
 */
@Composable
fun formatNumber(number: Number): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(number, locale) { formatNumber(number = number, locale = locale) }
}
