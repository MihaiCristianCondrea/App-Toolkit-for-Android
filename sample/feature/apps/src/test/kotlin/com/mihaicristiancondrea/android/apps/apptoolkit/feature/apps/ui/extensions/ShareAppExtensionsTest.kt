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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.extensions

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.core.content.IntentCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.constants.AppLinks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class ShareAppExtensionsTest {

    private val baseContext: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `shareAppListing launches chooser with localized subject, message, and Play Store URL`() {
        val context = RecordingContext(base = baseContext)

        assertTrue(context.shareAppListing(packageName = "com.example.cleaner", appName = "Smart Cleaner"))

        val chooser = context.intents.single()
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertEquals(
            context.getString(R.string.app_details_share_title),
            chooser.getStringExtra(Intent.EXTRA_TITLE),
        )
        assertTrue(chooser.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)

        val sendIntent = IntentCompat.getParcelableExtra(chooser, Intent.EXTRA_INTENT, Intent::class.java)
        assertNotNull(sendIntent)
        assertEquals(Intent.ACTION_SEND, sendIntent!!.action)
        assertEquals("text/plain", sendIntent.type)
        assertEquals("Smart Cleaner", sendIntent.getStringExtra(Intent.EXTRA_SUBJECT))
        assertEquals(
            context.getString(
                R.string.app_details_share_text,
                "Smart Cleaner",
                "${AppLinks.PLAY_STORE_APP}com.example.cleaner",
            ),
            sendIntent.getStringExtra(Intent.EXTRA_TEXT),
        )
    }

    @Test
    fun `shareAppListing rejects invalid package names without starting an activity`() {
        val context = RecordingContext(base = baseContext)

        assertFalse(context.shareAppListing(packageName = "invalid", appName = "Smart Cleaner"))
        assertTrue(context.intents.isEmpty())
    }

    @Test
    fun `shareAppListing returns false when no activity can handle the chooser`() {
        val context = RecordingContext(base = baseContext) {
            throw ActivityNotFoundException()
        }

        assertFalse(context.shareAppListing(packageName = "com.example.cleaner", appName = "Smart Cleaner"))
        assertEquals(1, context.intents.size)
    }

    private class RecordingContext(
        base: Context,
        private val onStart: (Intent) -> Unit = {},
    ) : ContextWrapper(base) {
        val intents = mutableListOf<Intent>()

        override fun startActivity(intent: Intent) {
            intents += Intent(intent)
            onStart(intent)
        }
    }
}
