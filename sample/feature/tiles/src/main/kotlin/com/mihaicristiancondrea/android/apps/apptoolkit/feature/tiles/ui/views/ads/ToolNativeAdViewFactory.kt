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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ads

import android.content.Context
import android.content.res.ColorStateList
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.NativeAdFontWeights
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.useAppFont
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.withTopMargin
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPresentation
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.DefaultNativeAdViewFactory
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.NativeAdViewFactory
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.NativeAdViewHolder
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.advertiserView
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.bodyView
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.callToActionView
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.headlineView
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.iconFrameView
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.nativeAdRoot
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.roundedDrawable
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.sponsoredLabelView

/**
 * The tool overviews' ad as the marketing kit draws it (`.qt-ad` in marketing/ui/src/kit/kit.css): a
 * "Sponsored content" title like the sections' own, then a card with the advertiser's icon in a
 * shape, its headline, line and name, and one full-width filled action.
 *
 * The card, its title icon, the advertiser's name and the action take
 * [ToolCardDefaults.sponsoredColors], light or dark as the host's surface is, so the ad stays apart
 * from the tool cards around it. The title text keeps the host's `onSurface`, like the sections'.
 *
 * The title is the ad's disclosure label, so it stays inside the `NativeAdView` as AdMob requires;
 * it is only drawn as a section title instead of a chip. Every other presentation keeps the
 * library's layout.
 */
class ToolNativeAdViewFactory : NativeAdViewFactory {
    private val defaultFactory = DefaultNativeAdViewFactory()

    override fun createViewHolder(context: Context, presentation: NativeAdPresentation): NativeAdViewHolder =
        if (presentation == NativeAdPresentation.Compact) createToolAd(context) else defaultFactory.createViewHolder(context, presentation)
}

private fun createToolAd(context: Context): NativeAdViewHolder {
    val root = nativeAdRoot(context)
    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    // The section title: a 20dp icon and the label in the title type, as ToolSection draws it.
    val header = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPaddingRelative(context.dp(4), 0, 0, 0)
    }
    val headerIcon = ImageView(context).apply {
        setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_sponsored_content))
        importantForAccessibility = ImageView.IMPORTANT_FOR_ACCESSIBILITY_NO
        layoutParams = LinearLayout.LayoutParams(context.dp(20), context.dp(20))
    }
    val label = sponsoredLabelView(context).apply {
        isAllCaps = false
        setPadding(0, 0, 0, 0)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        useAppFont(weight = NativeAdFontWeights.SEMI_BOLD)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { marginStart = context.dp(8) }
    }
    header.addView(headerIcon)
    header.addView(label)

    // The card: 20dp in, the face and the text side by side, the action across the bottom.
    val card = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        val padding = context.dp(20)
        setPadding(padding, padding, padding, padding)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = context.dp(12) }
    }
    val row = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val iconFrame = iconFrameView(context, sizeDp = FACE_SIZE_DP)
    val icon = iconFrame.getChildAt(0) as ImageView
    val texts = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = context.dp(16) }
    }
    val headline = headlineView(context, maxLines = 2).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
        useAppFont(weight = NativeAdFontWeights.SEMI_BOLD)
    }
    val body = bodyView(context, maxLines = 2).withTopMargin(context.dp(2))
    val advertiser = advertiserView(context).withTopMargin(context.dp(4)).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
        useAppFont(weight = NativeAdFontWeights.MEDIUM)
    }
    texts.addView(headline)
    texts.addView(body)
    texts.addView(advertiser)
    row.addView(iconFrame)
    row.addView(texts)

    val callToAction = callToActionView(context).apply {
        minHeight = context.dp(40)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = context.dp(16) }
    }
    card.addView(row)
    card.addView(callToAction)

    content.addView(header)
    content.addView(card)
    root.addView(content)

    return NativeAdViewHolder(
        presentation = NativeAdPresentation.Compact,
        root = root,
        content = content,
        label = label,
        media = null,
        mediaFrame = null,
        icon = icon,
        iconFrame = iconFrame,
        headline = headline,
        body = body,
        advertiser = advertiser,
        callToAction = callToAction,
        decorate = { palette, _ ->
            // The label reads as the section's title, not as a chip; the rest takes the sponsored colours.
            val colors = ToolCardDefaults.sponsoredColors(dark = Color(palette.surface).luminance() < .5f)
            label.background = null
            label.setTextColor(palette.onSurface)
            headerIcon.imageTintList = ColorStateList.valueOf(colors.accent.toArgb())
            card.background = roundedDrawable(color = colors.container.toArgb(), radiusPx = context.dp(28))
            advertiser.setTextColor(colors.supporting.toArgb())
            // Tint the library's filled pill so its shape and padding stay the library's own.
            callToAction.backgroundTintList = ColorStateList.valueOf(colors.accent.toArgb())
            callToAction.setTextColor(colors.container.toArgb())
        },
    )
}

private const val FACE_SIZE_DP = 88
