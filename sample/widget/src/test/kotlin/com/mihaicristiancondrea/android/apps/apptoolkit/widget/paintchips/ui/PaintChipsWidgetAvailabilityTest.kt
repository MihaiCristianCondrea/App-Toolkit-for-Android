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

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.receivers.PaintChipsWidgetReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/**
 * The widget is offered from Android 12 only, from installation, and the Material Colors tool's
 * pin action follows the launcher's support.
 */
@RunWith(AndroidJUnit4::class)
class PaintChipsWidgetAvailabilityTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val manager: AppWidgetManager get() = AppWidgetManager.getInstance(context)

    @Test
    @Config(sdk = [31])
    fun `Android 12 enables the widget from its resources, without the app having run`() {
        assertTrue(context.resources.getBoolean(R.bool.paint_chips_widget_enabled))
    }

    @Test
    @Config(sdk = [30])
    fun `Android 11 leaves the widget disabled, so the picker never lists it`() {
        assertFalse(context.resources.getBoolean(R.bool.paint_chips_widget_enabled))
    }

    @Test
    fun `the receiver takes its enabled state from that resource and carries the provider info`() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        val receiver = Regex("""<receiver\b[^>]*\.paintchips\.receivers\.PaintChipsWidgetReceiver".*?</receiver>""", RegexOption.DOT_MATCHES_ALL)
            .find(manifest)?.value.orEmpty()

        assertTrue(receiver, "android:enabled=\"@bool/paint_chips_widget_enabled\"" in receiver)
        assertTrue(receiver, "android.appwidget.action.APPWIDGET_UPDATE" in receiver)
        assertTrue(receiver, "android:resource=\"@xml/paint_chips_widget_info\"" in receiver)
    }

    @Test
    @Config(sdk = [31])
    fun `a launcher that can pin widgets is asked to add Paint Chips`() {
        shadowOf(manager).setRequestPinAppWidgetSupported(true)

        assertTrue(canRequestPaintChipsWidget(context = context))
        assertTrue(requestPaintChipsWidget(context = context))
        assertEquals(
            ComponentName(context, PaintChipsWidgetReceiver::class.java).className,
            "com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.receivers.PaintChipsWidgetReceiver",
        )
    }

    @Test
    @Config(sdk = [31])
    fun `a launcher that cannot pin widgets hides the action and is never asked`() {
        shadowOf(manager).setRequestPinAppWidgetSupported(false)

        assertFalse(canRequestPaintChipsWidget(context = context))
        assertFalse(requestPaintChipsWidget(context = context))
    }

    @Test
    @Config(sdk = [30])
    fun `Android 11 never offers the action, even on a launcher that can pin widgets`() {
        shadowOf(manager).setRequestPinAppWidgetSupported(true)

        assertFalse(canRequestPaintChipsWidget(context = context))
        assertFalse(requestPaintChipsWidget(context = context))
    }
}
