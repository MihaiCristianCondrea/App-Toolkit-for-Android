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

import android.graphics.Outline
import android.graphics.Path
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.PathShape
import android.view.View
import android.view.ViewOutlineProvider

/**
 * Fills [path] with [color], rescaled from the size it was measured at to whatever bounds the view
 * ends up with.
 */
fun pathDrawable(color: Int, path: Path, sourceSize: Float): ShapeDrawable =
    ShapeDrawable(PathShape(path, sourceSize, sourceSize)).apply { paint.color = color }

/** A solid rectangle with round corners. */
fun roundedDrawable(color: Int, radiusPx: Int): GradientDrawable = GradientDrawable().apply {
    shape = GradientDrawable.RECTANGLE
    cornerRadius = radiusPx.toFloat()
    setColor(color)
}

/** A solid circle, or an oval when the view is not square. */
fun ovalDrawable(color: Int): GradientDrawable = GradientDrawable().apply {
    shape = GradientDrawable.OVAL
    setColor(color)
}

/** Clips a view to round corners. The view also needs `clipToOutline`. */
fun roundedOutline(radiusPx: Int): ViewOutlineProvider = object : ViewOutlineProvider() {
    override fun getOutline(view: View, outline: Outline) {
        outline.setRoundRect(0, 0, view.width, view.height, radiusPx.toFloat())
    }
}

/**
 * Clips a view to a rounded rectangle whose corner radius scales with the shorter side, so inset
 * advertiser bitmaps soften sharp corners proportionally across badge sizes.
 */
internal fun proportionalRoundedOutline(cornerFraction: Float): ViewOutlineProvider =
    object : ViewOutlineProvider() {
        override fun getOutline(view: View, outline: Outline) {
            val radius: Float = minOf(view.width, view.height) * cornerFraction
            outline.setRoundRect(0, 0, view.width, view.height, radius)
        }
    }
