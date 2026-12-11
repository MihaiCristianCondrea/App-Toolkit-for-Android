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

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MaterialColorsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.receivers.PaintChipsWidgetReceiver
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.constants.PaintChipsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.models.PaintChipsGrid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** What the chips show, in which order, and where each one leads. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [31])
class PaintChipsRemoteViewsTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the full grid draws all 65 chips, one palette per column, lightest tone on top`() {
        val grid = render(PaintChipsConstants.BREAKPOINTS.last().grid)

        assertEquals(5, grid.columnCount)
        assertEquals(13, grid.rowCount)
        val labels = (0 until grid.childCount).map { index -> (grid.getChildAt(index) as TextView).text.toString() }
        val expected = SystemPalette.entries.flatMap { palette ->
            SystemShade.entries.map { shade -> "${palette.label}-${shade.value}" }
        }
        assertEquals(expected, labels)
    }

    @Test
    fun `every size draws exactly its own chips, without repeats`() {
        PaintChipsConstants.BREAKPOINTS.forEach { breakpoint ->
            val grid = render(breakpoint.grid)
            val labels = (0 until grid.childCount).map { index -> (grid.getChildAt(index) as TextView).text.toString() }

            assertEquals(breakpoint.grid.palettes.size * breakpoint.grid.shades.size, labels.size)
            assertEquals(labels.size, labels.toSet().size)
            assertEquals(breakpoint.grid.palettes.size, grid.columnCount)
            assertEquals(breakpoint.grid.shades.size, grid.rowCount)
        }
    }

    @Test
    fun `a chip opens its own colour in the Material Colors sheet`() {
        val color = SystemColor(palette = SystemPalette.ACCENT2, shade = SystemShade.S700)
        val intent = shadowOf(paintChipPendingIntent(context = context, color = color)).savedIntent

        assertEquals(color, MaterialColorsLink.colorOf(intent = intent))
        assertEquals(context.packageName, intent.`package`)
    }

    @Test
    fun `different chips have different PendingIntents, and the same colour shares one`() {
        val pendingIntents: List<PendingIntent> = SystemPalette.entries.flatMap { palette ->
            SystemShade.entries.map { shade ->
                paintChipPendingIntent(context = context, color = SystemColor(palette = palette, shade = shade))
            }
        }

        assertEquals(65, pendingIntents.toSet().size)
        val accent = SystemColor(palette = SystemPalette.ACCENT1, shade = SystemShade.S500)
        assertEquals(paintChipPendingIntent(context, accent), paintChipPendingIntent(context, accent))
        assertNotEquals(
            paintChipPendingIntent(context, accent),
            paintChipPendingIntent(context, accent.copy(shade = SystemShade.S600)),
        )
    }

    @Test
    fun `every instance the launcher asks for is updated`() {
        val manager = AppWidgetManager.getInstance(context)
        val ids: IntArray = shadowOf(manager).createWidgets(PaintChipsWidgetReceiver::class.java, R.layout.paint_chips_grid, 3)

        PaintChipsWidgetReceiver().onUpdate(context, manager, ids)

        ids.forEach { id -> assertNotNull(shadowOf(manager).getViewFor(id)) }
    }

    private fun render(grid: PaintChipsGrid): GridLayout {
        val views = paintChipsGridRemoteViews(context = context, grid = grid)
        return views.apply(context, FrameLayout(context)) as GridLayout
    }
}
