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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates

import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.compose.ui.graphics.isUnspecified
import androidx.core.view.ViewCompat
import com.google.android.libraries.ads.mobile.sdk.common.AdChoicesView
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.NativeAdFontWeights
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.useAppFont
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.withTopMargin
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdCallToActionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPresentation

/**
 * - The disclosure label is the group's title, in the type and color of the titles around it, and
 *   stays inside the ad view as AdMob requires.
 * - AdChoices sits at the end of the title instead of over the tile.
 * - The icon is drawn like an app icon: a circle, on the white Android puts behind app icons.
 * - The filled action takes the primary color, since the tile is the page's quiet surface.
 */
internal fun createTitledGroup(context: Context): NativeAdViewHolder {
    val root = nativeAdRoot(context = context)
    val content = verticalContent(context = context, padding = 0)

    val title = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(context.dp(4), 0, context.dp(4), 0)
    }
    val label = sponsoredLabelView(context = context).apply {
        isAllCaps = false
        textAlignment = View.TEXT_ALIGNMENT_VIEW_START
        setPadding(0, 0, 0, 0)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        ViewCompat.setAccessibilityHeading(this, true)
    }
    val adChoices = AdChoicesView(context).apply {
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { marginStart = context.dp(8) }
    }
    title.addView(label)
    title.addView(adChoices)

    val tile = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val padding = context.dp(12)
        setPadding(padding, padding, padding, padding)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = context.dp(8) }
    }
    val iconFrame = iconFrameView(context = context, sizeDp = 44, radiusDp = 22)
    val icon = iconFrame.getChildAt(0) as ImageView
    val texts = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = context.dp(12)
            marginEnd = context.dp(12)
        }
    }
    val headline = headlineView(context = context, maxLines = 1).apply {
        useAppFont(weight = NativeAdFontWeights.MEDIUM)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        includeFontPadding = false
    }
    val body = bodyView(context = context, maxLines = 2).withTopMargin(margin = context.dp(2)).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        includeFontPadding = false
    }
    texts.addView(headline)
    texts.addView(body)
    val callToAction = callToActionView(context = context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        includeFontPadding = false
        minWidth = context.dp(72)
        minHeight = context.dp(36)
    }
    tile.addView(iconFrame)
    tile.addView(texts)
    tile.addView(callToAction)

    content.addView(title)
    content.addView(tile)
    root.addView(content)
    root.adChoicesView = adChoices

    return NativeAdViewHolder(
        presentation = NativeAdPresentation.TitledGroup,
        root = root,
        content = content,
        label = label,
        media = null,
        mediaFrame = null,
        icon = icon,
        iconFrame = iconFrame,
        headline = headline,
        body = body,
        advertiser = null,
        callToAction = callToAction,
        decorate = { palette, style ->
            label.background = null
            label.setTextColor(palette.onSurfaceVariant)
            tile.background = roundedDrawable(color = palette.surfaceContainerHigh, radiusPx = context.dp(24))
            if (style.badgeShape == null && style.badgeColor.isUnspecified) {
                iconFrame.background = ovalDrawable(color = Color.WHITE)
            }
            if (style.callToAction == NativeAdCallToActionStyle.Filled) {
                callToAction.background = roundedDrawable(color = palette.primary, radiusPx = context.dp(18))
                callToAction.setTextColor(palette.onPrimary)
                callToAction.setPadding(context.dp(14), context.dp(8), context.dp(14), context.dp(8))
            }
        },
    )
}
