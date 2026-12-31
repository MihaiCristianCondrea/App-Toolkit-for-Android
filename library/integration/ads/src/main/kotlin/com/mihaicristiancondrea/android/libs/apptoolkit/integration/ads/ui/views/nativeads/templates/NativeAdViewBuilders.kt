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
import android.view.ViewGroup
import android.widget.LinearLayout
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView

/** The view a native ad is drawn in, as wide as its place. The SDK counts taps only inside it. */
fun nativeAdRoot(
    context: Context,
    height: Int = ViewGroup.LayoutParams.WRAP_CONTENT,
): NativeAdView = NativeAdView(context).apply {
    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height)
}

/** A column inside the ad, with [padding] pixels on every side. */
fun verticalContent(context: Context, padding: Int): LinearLayout = LinearLayout(context)
    .apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, padding, padding, padding)
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
    }
