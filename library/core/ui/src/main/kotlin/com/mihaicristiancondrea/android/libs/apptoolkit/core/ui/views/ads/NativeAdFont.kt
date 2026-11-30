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

@file:JvmName("NativeAdViewBuildersKt")
@file:JvmMultifileClass

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.ads

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.R as DesignSystemR

const val FONT_WEIGHT_REGULAR: Int = 400

const val FONT_WEIGHT_MEDIUM: Int = 500

const val FONT_WEIGHT_SEMI_BOLD: Int = 600

const val FONT_WEIGHT_BOLD: Int = 700

/**
 * Sets the app's typeface (Google Sans Flex) at [weight], so an ad's text matches the Compose text
 * around it instead of falling back to the system font.
 *
 * Before API 28 a variable font cannot be asked for a weight, so 600 and above fall back to bold.
 */
fun TextView.useAppFont(weight: Int = FONT_WEIGHT_REGULAR) {
    val base: Typeface = context.appTypeface() ?: Typeface.DEFAULT
    typeface = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        Typeface.create(base, weight, false)
    } else {
        Typeface.create(base, if (weight >= FONT_WEIGHT_SEMI_BOLD) Typeface.BOLD else Typeface.NORMAL)
    }
}

private fun Context.appTypeface(): Typeface? =
    runCatching { ResourcesCompat.getFont(this, DesignSystemR.font.google_sans_flex_variable) }.getOrNull()
