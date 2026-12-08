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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The five system palettes and their 65 public color resources. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [31])
class SystemPaletteTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the palettes are the two neutrals then the three accents, with Android's short names`() {
        assertEquals(listOf("N1", "N2", "A1", "A2", "A3"), SystemPalette.entries.map(SystemPalette::label))
    }

    @Test
    fun `there are thirteen shades from 0 to 1000 in Android's order`() {
        assertEquals(
            listOf(0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000),
            SystemShade.entries.map(SystemShade::value),
        )
    }

    @Test
    fun `every shade of every palette is the public system resource of that name`() {
        val prefixes = mapOf(
            SystemPalette.NEUTRAL1 to "system_neutral1_",
            SystemPalette.NEUTRAL2 to "system_neutral2_",
            SystemPalette.ACCENT1 to "system_accent1_",
            SystemPalette.ACCENT2 to "system_accent2_",
            SystemPalette.ACCENT3 to "system_accent3_",
        )
        val resources = SystemPalette.entries.flatMap { palette ->
            SystemShade.entries.map { shade ->
                val id = palette.colorRes(shade = shade)
                assertEquals("android", context.resources.getResourcePackageName(id))
                assertEquals(prefixes.getValue(palette) + shade.value, context.resources.getResourceEntryName(id))
                id
            }
        }

        assertEquals(65, resources.toSet().size)
    }

    @Test
    fun `labels and values look palettes and shades up, and nothing else`() {
        SystemPalette.entries.forEach { palette -> assertEquals(palette, SystemPalette.of(label = palette.label)) }
        SystemShade.entries.forEach { shade -> assertEquals(shade, SystemShade.of(value = shade.value)) }
        assertNull(SystemPalette.of(label = "A4"))
        assertNull(SystemShade.of(value = 450))
    }

    @Test
    fun `a color is labelled the way the widget labels its chip`() {
        assertEquals("A1-500", SystemColor(palette = SystemPalette.ACCENT1, shade = SystemShade.S500).label)
        assertEquals("N2-0", SystemColor(palette = SystemPalette.NEUTRAL2, shade = SystemShade.S0).label)
    }
}
