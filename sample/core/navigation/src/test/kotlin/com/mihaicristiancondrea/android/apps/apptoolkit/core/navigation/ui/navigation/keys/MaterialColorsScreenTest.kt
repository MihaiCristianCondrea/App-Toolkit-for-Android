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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.keys

import android.content.Intent
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The link a Paint Chips chip sends and the key the app turns it back into. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class MaterialColorsScreenTest {

    private val colors: List<SystemColor> = SystemPalette.entries.flatMap { palette ->
        SystemShade.entries.map { shade -> SystemColor(palette = palette, shade = shade) }
    }

    @Test
    fun `every chip's link opens the page on that chip's colour`() {
        colors.forEach { color ->
            val intent = MaterialColorsScreen.intentFor(packageName = PACKAGE, color = color)

            assertEquals(MaterialColorsScreen(color = color), MaterialColorsScreen.of(intent = intent))
        }
    }

    @Test
    fun `links stay inside the app and differ in their data, so no two chips share a PendingIntent`() {
        val intents = colors.map { color -> MaterialColorsScreen.intentFor(packageName = PACKAGE, color = color) }

        intents.forEach { intent ->
            assertEquals(PACKAGE, intent.`package`)
            assertEquals(MaterialColorsScreen.ACTION_OPEN_SYSTEM_COLOR, intent.action)
        }
        assertEquals(65, intents.map(Intent::getData).toSet().size)
        assertEquals(
            Uri.parse("apptoolkit://system-color/A1/500"),
            MaterialColorsScreen.intentFor(PACKAGE, SystemColor(SystemPalette.ACCENT1, SystemShade.S500)).data,
        )
    }

    @Test
    fun `an intent that is not a well-formed colour link opens nothing`() {
        listOf(
            Intent(Intent.ACTION_VIEW, Uri.parse("apptoolkit://system-color/A1/500")),
            Intent(MaterialColorsScreen.ACTION_OPEN_SYSTEM_COLOR),
            Intent(MaterialColorsScreen.ACTION_OPEN_SYSTEM_COLOR, Uri.parse("https://system-color/A1/500")),
            Intent(MaterialColorsScreen.ACTION_OPEN_SYSTEM_COLOR, Uri.parse("apptoolkit://other/A1/500")),
            Intent(MaterialColorsScreen.ACTION_OPEN_SYSTEM_COLOR, Uri.parse("apptoolkit://system-color/A4/500")),
            Intent(MaterialColorsScreen.ACTION_OPEN_SYSTEM_COLOR, Uri.parse("apptoolkit://system-color/A1/450")),
            Intent(MaterialColorsScreen.ACTION_OPEN_SYSTEM_COLOR, Uri.parse("apptoolkit://system-color/A1")),
            Intent(MaterialColorsScreen.ACTION_OPEN_SYSTEM_COLOR, Uri.parse("apptoolkit://system-color/A1/500/x")),
        ).forEach { intent -> assertNull(intent.toString(), MaterialColorsScreen.of(intent = intent)) }
    }

    private companion object {
        const val PACKAGE = "com.example.app"
    }
}
