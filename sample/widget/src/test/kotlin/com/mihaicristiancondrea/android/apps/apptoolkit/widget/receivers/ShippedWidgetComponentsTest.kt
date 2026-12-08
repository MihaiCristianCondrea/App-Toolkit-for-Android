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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.receivers

import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.AppIconsWidget
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * The component names release 26.11.04 shipped. Android binds placed widgets to their receiver's
 * name, and Glance's trampoline `PendingIntent`s to its activity's, so these must not change.
 */
class ShippedWidgetComponentsTest {

    private val manifest: String = File("src/main/AndroidManifest.xml").readText()

    @Test
    fun `the App Icons receiver keeps its shipped name and draws the App Icons widget`() {
        assertEquals(SHIPPED_RECEIVER, AppIconsWidgetReceiver::class.java.name)
        assertTrue("android:name=\"$SHIPPED_RECEIVER\"" in manifest)
        assertIs<AppIconsWidget>(AppIconsWidgetReceiver().glanceAppWidget)
    }

    @Test
    fun `Glance's trampoline keeps its component name through the alias`() {
        val alias = Regex("""<activity-alias\b.*?/>""", RegexOption.DOT_MATCHES_ALL).find(manifest)?.value.orEmpty()

        assertTrue("android:name=\"androidx.glance.appwidget.action.InvisibleActionTrampolineActivity\"" in alias, alias)
        assertTrue("android:targetActivity=\"$TRAMPOLINE\"" in alias, alias)
        assertTrue("android:name=\"$TRAMPOLINE\"" in manifest)
    }

    private companion object {
        const val SHIPPED_RECEIVER = "com.mihaicristiancondrea.android.apps.apptoolkit.widget.receivers.AppIconsWidgetReceiver"
        const val TRAMPOLINE =
            "com.mihaicristiancondrea.android.apps.apptoolkit.widget.shared.ui.SampleInvisibleActionTrampolineActivity"
    }
}
