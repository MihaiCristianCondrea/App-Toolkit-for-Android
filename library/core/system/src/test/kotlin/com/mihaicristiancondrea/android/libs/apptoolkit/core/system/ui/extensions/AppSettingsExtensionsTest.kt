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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.extensions

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.constants.AppActionConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class AppSettingsExtensionsTest {

    private val baseContext: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun `openAppInfoSettings launches application details with package URI`() {
        val context = RecordingContext(base = baseContext)

        assertTrue(context.openAppInfoSettings(packageName = "com.example.app"))

        assertEquals(1, context.intents.size)
        val intent = context.intents.single()
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, intent.action)
        assertEquals(Uri.fromParts("package", "com.example.app", null), intent.data)
        assertTrue(intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
    }

    @Test
    fun `openAppInfoSettings defaults to receiver package name`() {
        val context = RecordingContext(base = baseContext)

        assertTrue(context.openAppInfoSettings())

        val intent = context.intents.single()
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, intent.action)
        assertEquals(Uri.fromParts("package", context.packageName, null), intent.data)
    }

    @Test
    fun `openAppInfoSettings does not force new task flag from an Activity context`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

        assertTrue(activity.openAppInfoSettings(packageName = "com.example.app"))

        val startedIntent = shadowOf(activity).nextStartedActivity
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, startedIntent.action)
        assertEquals(Uri.fromParts("package", "com.example.app", null), startedIntent.data)
        assertEquals(0, startedIntent.flags and Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    @Test
    fun `openAppInfoSettings follows OEM fallback chain when earlier handlers fail`() {
        val context = RecordingContext(base = baseContext) { intent ->
            when (intent.action) {
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS -> throw ActivityNotFoundException()
                Settings.ACTION_APPLICATION_SETTINGS -> throw SecurityException()
                Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS -> throw ActivityNotFoundException()
            }
        }

        assertTrue(context.openAppInfoSettings(packageName = "com.example.app"))

        assertEquals(
            listOf(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Settings.ACTION_APPLICATION_SETTINGS,
                Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS,
                Settings.ACTION_SETTINGS,
            ),
            context.intents.map { it.action },
        )
    }

    @Test
    fun `openAppInfoSettings returns false when no settings handler is available`() {
        val context = RecordingContext(base = baseContext) {
            throw ActivityNotFoundException()
        }

        assertFalse(context.openAppInfoSettings(packageName = "com.example.app"))

        assertEquals(
            listOf(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Settings.ACTION_APPLICATION_SETTINGS,
                Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS,
                Settings.ACTION_SETTINGS,
            ),
            context.intents.map { it.action },
        )
    }

    @Test
    fun `openAppInfoSettings rejects invalid package names without starting an activity`() {
        val context = RecordingContext(base = baseContext)

        assertFalse(context.openAppInfoSettings(packageName = "invalid"))
        assertFalse(context.openAppInfoSettings(packageName = "com..app"))
        assertTrue(context.intents.isEmpty())
    }

    @Test
    fun `openAppNotificationSettings includes standard and legacy OEM package extras`() {
        val context = RecordingContext(base = baseContext)

        assertTrue(context.openAppNotificationSettings(packageName = "com.example.app"))

        val intent = context.intents.single()
        assertEquals(Settings.ACTION_APP_NOTIFICATION_SETTINGS, intent.action)
        assertEquals("com.example.app", intent.getStringExtra(Settings.EXTRA_APP_PACKAGE))
        assertEquals("com.example.app", intent.getStringExtra(AppActionConstants.LEGACY_EXTRA_APP_PACKAGE))
        assertEquals("com.example.app", intent.getStringExtra(AppActionConstants.LEGACY_PROVIDER_EXTRA_APP_PACKAGE))
        assertTrue(intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
    }

    @Test
    fun `openAppNotificationSettings falls back to app info when notification settings fails`() {
        val context = RecordingContext(base = baseContext) { intent ->
            if (intent.action == Settings.ACTION_APP_NOTIFICATION_SETTINGS) {
                throw ActivityNotFoundException()
            }
        }

        assertTrue(context.openAppNotificationSettings(packageName = "com.example.app"))

        assertEquals(
            listOf(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            ),
            context.intents.map { it.action },
        )
        assertEquals(
            Uri.fromParts("package", "com.example.app", null),
            context.intents.last().data,
        )
    }

    @Test
    fun `openAppNotificationSettings returns false when all handlers are unavailable`() {
        val context = RecordingContext(base = baseContext) {
            throw ActivityNotFoundException()
        }

        assertFalse(context.openAppNotificationSettings(packageName = "com.example.app"))

        assertEquals(
            listOf(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Settings.ACTION_APPLICATION_SETTINGS,
                Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS,
                Settings.ACTION_SETTINGS,
            ),
            context.intents.map { it.action },
        )
    }

    @Test
    fun `openAppNotificationSettings rejects invalid package names without starting an activity`() {
        val context = RecordingContext(base = baseContext)

        assertFalse(context.openAppNotificationSettings(packageName = ""))
        assertFalse(context.openAppNotificationSettings(packageName = "com.1app"))
        assertTrue(context.intents.isEmpty())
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
