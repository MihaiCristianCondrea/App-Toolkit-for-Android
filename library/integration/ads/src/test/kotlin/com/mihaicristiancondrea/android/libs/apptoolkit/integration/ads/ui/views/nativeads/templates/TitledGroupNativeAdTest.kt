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
import android.content.pm.ApplicationInfo
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.graphics.toColorInt
import androidx.core.view.ViewCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.extensions.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdCallToActionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPalette
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPresentation
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The ad that is a group of its own: its label is the title above the tile, inside the ad view. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TitledGroupNativeAdTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val primary = "#6B5F10".toColorInt()
    private val onPrimary = "#FFFFFF".toColorInt()
    private val onSurfaceVariant = "#4B4739".toColorInt()
    private val tileColor = "#EEE8DA".toColorInt()
    private val palette = NativeAdPalette(
        surface = 0,
        surfaceContainer = 0,
        onSurface = 0,
        onSurfaceVariant = onSurfaceVariant,
        primary = primary,
        secondaryContainer = 0,
        onSecondaryContainer = 0,
        surfaceContainerHighest = 0,
        surfaceVariant = 0,
        surfaceContainerHigh = tileColor,
        onPrimary = onPrimary,
    )

    @Test
    fun the_label_is_the_title_of_the_group() {
        val holder = createHolder()

        assertNull(holder.label.background)
        assertFalse(holder.label.isAllCaps)
        assertEquals(onSurfaceVariant, holder.label.currentTextColor)
        assertTrue(ViewCompat.isAccessibilityHeading(holder.label))
        val [title, tile] = (0 until holder.content.childCount).map { index -> holder.content.getChildAt(index) }
        assertEquals(title, holder.label.parent)
        assertEquals(title, requireNotNull(holder.root.adChoicesView).parent)
        assertEquals(tileColor, (tile.background as GradientDrawable).color?.defaultColor)
        assertEquals(tile, requireNotNull(holder.iconFrame).parent)
    }

    @Test
    fun the_action_takes_the_primary_color_and_keeps_its_least_size() {
        val holder = createHolder()
        val action = requireNotNull(holder.callToAction)

        assertEquals(primary, (action.background as GradientDrawable).color?.defaultColor)
        assertEquals(onPrimary, action.currentTextColor)
        assertEquals(context.dp(36), action.height)
        assertEquals(context.dp(72), action.width)
    }

    @Test
    fun a_style_can_turn_the_action_into_a_text_button() {
        val holder = createHolder(NativeAdStyle(callToAction = NativeAdCallToActionStyle.Text))
        val action = requireNotNull(holder.callToAction)

        assertNull(action.background)
        assertEquals(primary, action.currentTextColor)
    }

    @Test
    fun a_text_in_another_direction_stays_beside_the_icon() {
        context.applicationInfo.flags = context.applicationInfo.flags or ApplicationInfo.FLAG_SUPPORTS_RTL
        val holder = createHolder(layoutDirection = View.LAYOUT_DIRECTION_RTL)
        val headline = holder.headline

        assertEquals(headline.width.toFloat(), headline.layout.getLineRight(0), 1f)
        assertTrue(requireNotNull(holder.iconFrame).left > (headline.parent as View).left)
    }

    @Test
    fun it_has_no_advertiser_line() {
        val holder = createHolder()

        assertNull(holder.advertiser)
        assertNotNull(holder.body)
    }

    private fun createHolder(
        style: NativeAdStyle = NativeAdStyle(),
        layoutDirection: Int = View.LAYOUT_DIRECTION_LTR,
    ): NativeAdViewHolder {
        val holder = DefaultNativeAdViewFactory().createViewHolder(context, NativeAdPresentation.TitledGroup)
        holder.root.layoutDirection = layoutDirection
        holder.applyPalette(palette, style)
        holder.label.text = "Sponsored content"
        holder.headline.text = "Android Insider"
        holder.body?.text = "News, guides and tips about Android, every day."
        holder.callToAction?.text = "Get"
        holder.root.measure(
            View.MeasureSpec.makeMeasureSpec(context.dp(360), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
        )
        holder.root.layout(0, 0, holder.root.measuredWidth, holder.root.measuredHeight)
        return holder
    }
}
