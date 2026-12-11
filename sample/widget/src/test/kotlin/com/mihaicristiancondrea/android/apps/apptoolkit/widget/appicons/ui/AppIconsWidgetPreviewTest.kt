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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.xmlpull.v1.XmlPullParser
import java.io.File

/**
 * Verifies the redesigned App Icons widget picker previews across Android 12+ light/dark themes
 * and pre-Android 12 static drawables, and guards the unrestricted resize metadata.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppIconsWidgetPreviewTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    @Config(sdk = [31], qualifiers = "xxhdpi")
    fun `the Android 12 preview renders the redesigned header, nine bundled icons, and app labels`() {
        val preview = inflate(R.layout.app_icons_widget_preview)

        val appIcons = preview.descendants()
            .filterIsInstance<ImageView>()
            .filter { it.tag == "preview_app_icon" }
        val texts = preview.descendants().filterIsInstance<TextView>().map { it.text.toString() }

        assertEquals(9, appIcons.size)
        appIcons.forEach { icon -> assertNotNull(icon.drawable) }
        assertTrue(context.getString(R.string.widget_apps_header_title) in texts)
        assertTrue("App Toolkit" in texts)
        assertEquals(android.R.id.background, preview.id)
        save(preview, "app_icons_preview_v31_light")
    }

    @Test
    @Config(sdk = [31], qualifiers = "night-xxhdpi")
    fun `the Android 12 preview follows dark mode`() {
        save(inflate(R.layout.app_icons_widget_preview), "app_icons_preview_v31_dark")
    }

    @Test
    @Config(sdk = [30], qualifiers = "xxhdpi")
    fun `older versions get a static image mirroring the redesigned catalog grid`() {
        val image = ContextCompat.getDrawable(context, R.drawable.app_icons_widget_preview)!!

        assertEquals(dp(210), image.intrinsicWidth)
        assertEquals(dp(210), image.intrinsicHeight)
        val bitmap = Bitmap.createBitmap(image.intrinsicWidth, image.intrinsicHeight, Bitmap.Config.ARGB_8888)
        image.setBounds(0, 0, bitmap.width, bitmap.height)
        image.draw(Canvas(bitmap))
        write(bitmap, "app_icons_preview_image_v30_light")
    }

    @Test
    @Config(sdk = [31], qualifiers = "xxhdpi")
    fun `the provider removes max resize restrictions and declares 3 by 3 target size`() {
        val info = providerAttributes(R.xml.app_icons_widget_info)

        assertEquals("@${R.layout.app_icons_widget_preview}", info["previewLayout"])
        assertEquals("@${R.drawable.app_icons_widget_preview}", info["previewImage"])
        assertEquals("@${R.layout.app_icons_widget_loading}", info["initialLayout"])
        assertEquals("3", info["targetCellWidth"])
        assertEquals("3", info["targetCellHeight"])
        assertNull(info["maxResizeWidth"])
        assertNull(info["maxResizeHeight"])
    }

    private fun inflate(layout: Int): View {
        val root = LayoutInflater.from(context).inflate(layout, null)
        val size = View.MeasureSpec.makeMeasureSpec(dp(220), View.MeasureSpec.EXACTLY)
        root.measure(size, size)
        root.layout(0, 0, root.measuredWidth, root.measuredHeight)
        return root
    }

    private fun providerAttributes(xml: Int): Map<String, String> {
        val parser = context.resources.getXml(xml)
        while (parser.next() != XmlPullParser.START_TAG) Unit
        return (0 until parser.attributeCount).associate { index ->
            parser.getAttributeName(index) to parser.getAttributeValue(index)
        }
    }

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        context.resources.displayMetrics,
    ).toInt()

    private fun save(view: View, name: String) {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        write(bitmap, name)
    }

    private fun write(bitmap: Bitmap, name: String) {
        val output = File("build/outputs/widget-previews/$name.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun View.descendants(): List<View> =
        if (this is ViewGroup) (0 until childCount).flatMap { listOf(getChildAt(it)) + getChildAt(it).descendants() } else emptyList()
}
