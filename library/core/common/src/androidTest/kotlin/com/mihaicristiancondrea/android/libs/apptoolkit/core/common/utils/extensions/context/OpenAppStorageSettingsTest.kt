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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OpenAppStorageSettingsTest {

    @Test
    fun directStorageSettingsOpensWithoutFallback() {
        val context = recordingContext()

        assertTrue(context.openAppStorageSettings())
        assertEquals(listOf(STORAGE_ACTION), context.intents.map { it.action })
        assertAppPackage(context)
    }

    @Test
    fun missingStorageActivityFallsBackToAppInfo() {
        val context = recordingContext { if (it.action == STORAGE_ACTION) throw ActivityNotFoundException() }

        assertTrue(context.openAppStorageSettings())
        assertFallback(context)
    }

    @Test
    fun deniedStorageActivityFallsBackToAppInfo() {
        val context = recordingContext { if (it.action == STORAGE_ACTION) throw SecurityException() }

        assertTrue(context.openAppStorageSettings())
        assertFallback(context)
    }

    @Test
    fun unavailableSettingsReturnsFalse() {
        val context = recordingContext { throw ActivityNotFoundException() }

        assertFalse(context.openAppStorageSettings())
        assertFallback(context)
    }

    private fun assertFallback(context: RecordingContext) {
        assertEquals(
            listOf(STORAGE_ACTION, Settings.ACTION_APPLICATION_DETAILS_SETTINGS),
            context.intents.map { it.action },
        )
        assertAppPackage(context)
    }

    private fun assertAppPackage(context: RecordingContext) {
        context.intents.forEach { intent ->
            assertEquals(Uri.fromParts("package", context.packageName, null), intent.data)
            assertTrue(intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        }
    }

    private fun recordingContext(onStart: (Intent) -> Unit = {}): RecordingContext =
        RecordingContext(
            base = InstrumentationRegistry.getInstrumentation().targetContext,
            onStart = onStart,
        )

    private class RecordingContext(
        base: Context,
        private val onStart: (Intent) -> Unit,
    ) : ContextWrapper(base) {
        val intents = mutableListOf<Intent>()

        override fun startActivity(intent: Intent) {
            intents += Intent(intent)
            onStart(intent)
        }
    }

    private companion object {
        const val STORAGE_ACTION = "com.android.settings.APP_STORAGE_SETTINGS"
    }
}
