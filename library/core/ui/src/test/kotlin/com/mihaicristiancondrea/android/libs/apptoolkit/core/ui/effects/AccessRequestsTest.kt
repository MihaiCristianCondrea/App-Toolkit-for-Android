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

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.states.AccessRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class AccessRequestsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val results = mutableListOf<Boolean>()
    private lateinit var access: AccessRequest

    @Test
    fun `a permission the app has is reported without asking`() {
        grantContacts()
        showPermissionRequest()

        assertTrue(access.isGranted)
        request()

        assertNull(startedDialog())
        assertEquals(listOf(true), results)
    }

    @Test
    fun `missing permissions are asked for together`() {
        showPermissionRequest()

        assertFalse(access.isGranted)
        assertFalse(access.opensSettings)
        request()

        assertEquals(CONTACTS, startedDialog()?.requestedPermissions?.toList())
        assertEquals(emptyList<Boolean>(), results)
    }

    @Test
    fun `granting in the dialog is reported`() {
        showPermissionRequest()
        request()

        grantContacts()
        answerDialog(isGranted = true)

        assertTrue(access.isGranted)
        assertEquals(listOf(true), results)
    }

    @Test
    fun `the dialog shows again after a first refusal`() {
        showPermissionRequest()
        request()
        refuse(isForGood = false)

        assertEquals(listOf(false), results)
        assertFalse(access.opensSettings)
        assertNull(startedPage())
    }

    @Test
    fun `a refusal for good leaves the settings to the next request`() {
        showPermissionRequest()
        request()
        refuse(isForGood = true)

        assertEquals(listOf(false), results)
        assertTrue(access.opensSettings)
        assertNull(startedPage())

        request()
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, startedPage()?.action)
        assertEquals(listOf(false), results)

        grantContacts()
        returnToTheScreen()
        assertTrue(access.isGranted)
        assertEquals(listOf(false, true), results)
    }

    @Test
    fun `an answer without a dialog opens the settings at once`() {
        showPermissionRequest()
        request()
        refuse(isForGood = true, isSilent = true)
        returnToTheScreen()

        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, startedPage()?.action)
        assertEquals(emptyList<Boolean>(), results)

        returnToTheScreen()
        assertEquals(listOf(false), results)
    }

    @Test
    fun `access from the settings is reported when the person is back`() {
        var hasAccess = false
        compose.setContent {
            access = rememberSettingsAccessRequest(
                isGranted = { hasAccess },
                openSettings = { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)); true },
                onResult = results::add,
            )
        }
        compose.waitForIdle()
        assertTrue(access.opensSettings)

        request()
        assertEquals(Settings.ACTION_USAGE_ACCESS_SETTINGS, startedPage()?.action)
        assertEquals(emptyList<Boolean>(), results)

        hasAccess = true
        returnToTheScreen()
        assertTrue(access.isGranted)
        assertEquals(listOf(true), results)

        returnToTheScreen()
        assertEquals(listOf(true), results)
    }

    @Test
    fun `a change made without a request shows on return and is not reported`() {
        showPermissionRequest()

        grantContacts()
        returnToTheScreen()

        assertTrue(access.isGranted)
        assertEquals(emptyList<Boolean>(), results)
    }

    @Test
    fun `a device without the settings page reports a refusal`() {
        compose.setContent {
            access = rememberSettingsAccessRequest(
                isGranted = { false },
                openSettings = { false },
                onResult = results::add,
            )
        }

        request()

        assertEquals(listOf(false), results)
    }

    private fun showPermissionRequest() {
        compose.setContent {
            access = rememberPermissionRequest(*CONTACTS.toTypedArray(), onResult = results::add)
        }
        compose.waitForIdle()
    }

    private fun request() {
        compose.runOnIdle { access.request() }
        compose.waitForIdle()
    }

    private fun refuse(isForGood: Boolean, isSilent: Boolean = false) {
        CONTACTS.forEach {
            shadowOf(compose.activity.packageManager).setShouldShowRequestPermissionRationale(it, !isForGood)
        }
        if (!isSilent) ShadowSystemClock.advanceBy(Duration.ofSeconds(2))
        answerDialog(isGranted = false)
    }

    private fun answerDialog(isGranted: Boolean) {
        val dialog = checkNotNull(startedDialog())
        val answer = if (isGranted) 0 else -1
        compose.runOnUiThread {
            compose.activity.onRequestPermissionsResult(
                dialog.requestCode,
                dialog.requestedPermissions,
                IntArray(dialog.requestedPermissions.size) { answer },
            )
        }
        compose.waitForIdle()
    }

    private fun grantContacts() =
        shadowOf(compose.activity.application).grantPermissions(*CONTACTS.toTypedArray())

    private fun returnToTheScreen() {
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
    }

    private fun startedDialog() = shadowOf(compose.activity).lastRequestedPermission

    /** The settings page opened since the last call. The permission dialog is a started activity too. */
    private fun startedPage(): Intent? = generateSequence { shadowOf(compose.activity).nextStartedActivity }
        .lastOrNull { it.action?.startsWith("android.settings.") == true }

    private companion object {
        val CONTACTS = listOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS)
    }
}
