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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/** Leaves [margin] pixels above a view of a `LinearLayout`. */
fun <T : View> T.withTopMargin(margin: Int): T = apply {
    (layoutParams as? LinearLayout.LayoutParams)?.topMargin = margin
}

/** Centres a text and its lines in a `LinearLayout`. */
fun TextView.centerHorizontally(): TextView = apply {
    gravity = Gravity.CENTER_HORIZONTAL
    (layoutParams as? LinearLayout.LayoutParams)?.gravity = Gravity.CENTER_HORIZONTAL
}

/** [value] dp in whole pixels of this screen. */
fun Context.dp(value: Int): Int =
    (value * resources.displayMetrics.density).toInt()
