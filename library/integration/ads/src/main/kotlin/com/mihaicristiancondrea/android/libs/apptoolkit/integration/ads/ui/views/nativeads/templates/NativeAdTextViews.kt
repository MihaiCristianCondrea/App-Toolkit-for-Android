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
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.NativeAdFontWeights
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.NativeAdViewMetricsConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.useAppFont

/** The label that says the content is an ad. */
fun sponsoredLabelView(context: Context): TextView = TextView(context).apply {
    useAppFont(weight = NativeAdFontWeights.MEDIUM)
    setTextSize(TypedValue.COMPLEX_UNIT_SP, NativeAdViewMetricsConstants.LABEL_TEXT_SIZE_SP)
    isAllCaps = true
    val horizontalPadding = context.dp(value = NativeAdViewMetricsConstants.LABEL_HORIZONTAL_PADDING_DP)
    val verticalPadding = context.dp(value = NativeAdViewMetricsConstants.LABEL_VERTICAL_PADDING_DP)
    setPadding(
        horizontalPadding,
        verticalPadding,
        horizontalPadding,
        verticalPadding,
    )
    layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
    )
}

/**
 * The ad's headline, bold by default.
 *
 * A screen whose own titles are not bold turns it off through `NativeAdStyle.headlineBold` rather
 * than here, so one placement can differ without every factory restating the default.
 */
fun headlineView(context: Context, maxLines: Int): TextView = TextView(context).apply {
    textAlignment = View.TEXT_ALIGNMENT_VIEW_START
    setTextSize(TypedValue.COMPLEX_UNIT_SP, NativeAdViewMetricsConstants.HEADLINE_TEXT_SIZE_SP)
    useAppFont(weight = NativeAdFontWeights.BOLD)
    this.maxLines = maxLines
    ellipsize = TextUtils.TruncateAt.END
    layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
    )
}

/** The ad's description, cut with an ellipsis after [maxLines]. */
fun bodyView(context: Context, maxLines: Int): TextView = TextView(context).apply {
    textAlignment = View.TEXT_ALIGNMENT_VIEW_START
    useAppFont()
    setTextSize(TypedValue.COMPLEX_UNIT_SP, NativeAdViewMetricsConstants.BODY_TEXT_SIZE_SP)
    this.maxLines = maxLines
    ellipsize = TextUtils.TruncateAt.END
    layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
    )
}

/** The advertiser's name, on one line. */
fun advertiserView(context: Context): TextView = TextView(context).apply {
    textAlignment = View.TEXT_ALIGNMENT_VIEW_START
    useAppFont()
    setTextSize(TypedValue.COMPLEX_UNIT_SP, NativeAdViewMetricsConstants.ADVERTISER_TEXT_SIZE_SP)
    maxLines = 1
    ellipsize = TextUtils.TruncateAt.END
    layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
    )
}

/**
 * The call to action.
 *
 * It carries no forced height: the button wraps its label plus padding, the way the rest of the
 * app's buttons do. A hardcoded minimum height made the CTA taller than its neighbours in every
 * presentation that puts it on a row with an icon or an advertiser line.
 */
fun callToActionView(context: Context): TextView = TextView(context).apply {
    useAppFont(weight = NativeAdFontWeights.MEDIUM)
    setTextSize(TypedValue.COMPLEX_UNIT_SP, NativeAdViewMetricsConstants.CTA_TEXT_SIZE_SP)
    maxLines = 1
    gravity = Gravity.CENTER
    setPadding(
        context.dp(NativeAdViewMetricsConstants.CTA_HORIZONTAL_PADDING_DP),
        context.dp(NativeAdViewMetricsConstants.CTA_VERTICAL_PADDING_DP),
        context.dp(NativeAdViewMetricsConstants.CTA_HORIZONTAL_PADDING_DP),
        context.dp(NativeAdViewMetricsConstants.CTA_VERTICAL_PADDING_DP),
    )
    layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
    )
}
