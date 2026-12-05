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
import android.graphics.Typeface
import android.os.Build
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.R as DesignSystemR
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.NativeAdFontWeights

/**
 * Sets the app's typeface (Google Sans Flex) at [weight], so an ad's text matches the Compose text
 * around it instead of falling back to the system font.
 *
 * Uses the variable font `'wght'` axis directly on API 26+ so intermediate weights such as Medium
 * (500) and SemiBold (600) match Compose's [androidx.compose.ui.text.font.FontVariation] rendering
 * instead of collapsing to regular or synthetic bold.
 */
fun TextView.useAppFont(weight: Int = NativeAdFontWeights.REGULAR) {
    val base: Typeface? = context.appTypeface()
    if (base != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        typeface = base
        fontVariationSettings = "'wght' $weight"
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        typeface = Typeface.create(base ?: Typeface.DEFAULT, weight, false)
    } else {
        typeface = Typeface.create(
            base ?: Typeface.DEFAULT,
            if (weight >= NativeAdFontWeights.SEMI_BOLD) Typeface.BOLD else Typeface.NORMAL,
        )
    }
}

private fun Context.appTypeface(): Typeface? =
    runCatching { ResourcesCompat.getFont(this, DesignSystemR.font.google_sans_flex_variable) }.getOrNull()
