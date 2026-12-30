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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.core.net.toUri
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class DocumentPickersTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val picked = mutableListOf<Uri>()
    private var cancelled = 0
    private val document = "content://documents/backup".toUri()

    @Test
    fun `an export suggests its name and hands over the new file`() {
        export()

        val picker = shadowOf(compose.activity).peekNextStartedActivityForResult().intent
        assertEquals(Intent.ACTION_CREATE_DOCUMENT, picker.action)
        assertEquals("application/json", picker.type)
        assertEquals("backup.json", picker.getStringExtra(Intent.EXTRA_TITLE))

        answer(document)
        assertEquals(listOf(document), picked)
        assertEquals(0, cancelled)
    }

    @Test
    fun `closing the picker is a cancel`() {
        import()

        answer(null)

        assertEquals(emptyList<Uri>(), picked)
        assertEquals(1, cancelled)
    }

    @Test
    fun `an import offers the types the device knows`() {
        shadowOf(MimeTypeMap.getSingleton()).addExtensionMimeTypeMapping("json", "application/json")

        import()

        assertEquals(listOf("application/json", "text/*"), offeredTypes())
        answer(document)
        assertEquals(listOf(document), picked)
    }

    @Test
    fun `an import offers every file when the device does not know a type`() {
        shadowOf(MimeTypeMap.getSingleton()).clearMappings()

        import()

        assertEquals(listOf("*/*"), offeredTypes())
    }

    @Test
    fun `a device without a picker says so instead of crashing`() {
        shadowOf(compose.activity.application).checkActivities(true)

        export()

        assertEquals("No app can open this", ShadowToast.getTextOfLatestToast())
        assertEquals(1, cancelled)
    }

    private fun export() {
        lateinit var open: (String) -> Unit
        compose.setContent {
            open = rememberDocumentExport("application/json", onCancel = { cancelled++ }, onCreated = picked::add)
        }
        compose.runOnIdle { open("backup.json") }
        compose.waitForIdle()
    }

    private fun import() {
        lateinit var open: () -> Unit
        compose.setContent {
            open = rememberDocumentImport(
                "application/json",
                "text/*",
                onCancel = { cancelled++ },
                onPicked = picked::add,
            )
        }
        compose.runOnIdle { open() }
        compose.waitForIdle()
    }

    private fun offeredTypes(): List<String>? = shadowOf(compose.activity)
        .peekNextStartedActivityForResult().intent.getStringArrayExtra(Intent.EXTRA_MIME_TYPES)?.toList()

    private fun answer(uri: Uri?) {
        val picker = shadowOf(compose.activity).nextStartedActivityForResult.intent
        compose.runOnUiThread {
            shadowOf(compose.activity).receiveResult(
                picker,
                if (uri == null) Activity.RESULT_CANCELED else Activity.RESULT_OK,
                uri?.let { Intent().setData(it) },
            )
        }
        compose.waitForIdle()
    }
}
