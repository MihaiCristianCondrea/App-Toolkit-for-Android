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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates

import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.NativeAdViewMetricsConstants

/**
 * Icon container. The icon itself is the registered `iconView`; the frame carries the rounded
 * background so the icon can keep its own padding without clipping the tint.
 */
fun iconFrameView(
    context: Context,
    sizeDp: Int,
    radiusDp: Int = NativeAdViewMetricsConstants.ICON_CORNER_RADIUS_DP,
    paddingDp: Int = 0,
): LinearLayout = LinearLayout(context).apply {
    val size: Int = context.dp(sizeDp)
    val padding: Int = context.dp(paddingDp)
    setPadding(padding, padding, padding, padding)
    gravity = Gravity.CENTER
    clipToOutline = true
    outlineProvider = roundedOutline(radiusPx = context.dp(radiusDp))
    layoutParams = LinearLayout.LayoutParams(size, size)
    addView(
        ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = null
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
        }
    )
}
