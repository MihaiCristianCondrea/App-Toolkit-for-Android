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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The link the App Icons widget header sends to open the More Apps bottom sheet in the host app. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class MoreAppsLinkTest {

    @Test
    fun `link stays inside the host app and matches back cleanly`() {
        val intent = MoreAppsLink.intentFor(packageName = PACKAGE)

        assertEquals(PACKAGE, intent.`package`)
        assertEquals(MoreAppsLink.ACTION_OPEN_MORE_APPS, intent.action)
        assertEquals(Uri.parse("apptoolkit://more-apps"), intent.data)
        assertTrue(MoreAppsLink.matches(intent = intent))
    }

    @Test
    fun `malformed or unrelated intents do not match the More Apps link`() {
        listOf(
            Intent(Intent.ACTION_VIEW, Uri.parse("apptoolkit://more-apps")),
            Intent(MoreAppsLink.ACTION_OPEN_MORE_APPS),
            Intent(MoreAppsLink.ACTION_OPEN_MORE_APPS, Uri.parse("https://more-apps")),
            Intent(MoreAppsLink.ACTION_OPEN_MORE_APPS, Uri.parse("apptoolkit://other")),
            Intent(MoreAppsLink.ACTION_OPEN_MORE_APPS, Uri.parse("apptoolkit://more-apps/extra")),
        ).forEach { intent ->
            assertFalse(intent.toString(), MoreAppsLink.matches(intent = intent))
        }
    }

    private companion object {
        const val PACKAGE = "com.example.app"
    }
}
