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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.GridLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.constants.PaintChipsConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.xmlpull.v1.XmlPullParser
import java.io.File

/**
 * Paint Chips' picker preview shows what the widget draws at its 3 x 2 default placement, and its
 * initial layout fits any size. Renders go to `build/outputs/widget-previews/` for a visual check.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [31], qualifiers = "xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PaintChipsWidgetPreviewTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the preview is the grid the widget draws at 200 by 120 dp, labels in full`() {
        val preview = inflate(R.layout.paint_chips_widget_preview, widthDp = 200, heightDp = 120) as GridLayout
        val labels = (0 until preview.childCount).map { (preview.getChildAt(it) as TextView).text.toString() }

        val grid = PaintChipsConstants.BREAKPOINTS.last { it.minWidthDp <= 200f && it.minHeightDp <= 120f }.grid
        val expected = grid.palettes.flatMap { palette -> grid.shades.map { shade -> "${palette.label}-${shade.value}" } }
        assertEquals(expected, labels)
        assertEquals(grid.palettes.size, preview.columnCount)
        assertEquals(grid.shades.size, preview.rowCount)
        (0 until preview.childCount).map { preview.getChildAt(it) as TextView }.forEach { chip ->
            assertTrue(chip.text.toString(), chip.layout.getEllipsisCount(0) == 0 && chip.lineCount == 1)
            assertTrue(chip.text.toString(), chip.paint.measureText(chip.text.toString()) <= chip.width - chip.totalPaddingLeft - chip.totalPaddingRight)
        }
        save(preview, "paint_chips_preview_v31_light")
    }

    @Test
    @Config(sdk = [31], qualifiers = "night-xxhdpi")
    fun `the preview in dark mode`() {
        save(inflate(R.layout.paint_chips_widget_preview, widthDp = 200, heightDp = 120), "paint_chips_preview_v31_dark")
    }

    @Test
    fun `the initial layout is one chip that fits the smallest and the default size`() {
        listOf(50 to 50, 200 to 120).forEach { (width, height) ->
            val chip = inflate(R.layout.paint_chips_widget_initial, widthDp = width, heightDp = height) as TextView

            assertEquals("A1-500", chip.text.toString())
            assertTrue(chip.paint.measureText(chip.text.toString()) <= chip.width - chip.totalPaddingLeft - chip.totalPaddingRight)
            save(chip, "paint_chips_initial_${width}x$height")
        }
    }

    @Test
    fun `the provider places 3 by 2 by default and still resizes down to one cell`() {
        val info = providerAttributes(R.xml.paint_chips_widget_info)

        assertEquals("3", info["targetCellWidth"])
        assertEquals("2", info["targetCellHeight"])
        assertEquals("50.0dip", info["minResizeWidth"])
        assertEquals("50.0dip", info["minResizeHeight"])
        assertEquals("@${R.layout.paint_chips_widget_preview}", info["previewLayout"])
        assertEquals("@${R.layout.paint_chips_widget_initial}", info["initialLayout"])
        assertEquals("0", info["updatePeriodMillis"])
    }

    private fun inflate(layout: Int, widthDp: Int, heightDp: Int): View {
        val root = LayoutInflater.from(context).inflate(layout, null)
        root.measure(
            View.MeasureSpec.makeMeasureSpec(dp(widthDp), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(dp(heightDp), View.MeasureSpec.EXACTLY),
        )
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
        val output = File("build/outputs/widget-previews/$name.png")
        output.parentFile?.mkdirs()
        output.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
