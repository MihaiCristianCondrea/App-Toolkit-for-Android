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
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class NotificationPermissionRequestTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val results = mutableListOf<Boolean>()

    @Test
    @Config(sdk = [36])
    fun `a missing permission is asked for`() {
        request()

        assertEquals(listOf(Manifest.permission.POST_NOTIFICATIONS), askedPermissions()?.toList())
    }

    @Test
    @Config(sdk = [36])
    fun `a granted permission is reported without asking`() {
        shadowOf(compose.activity.application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        request()

        assertNull(askedPermissions())
        assertEquals(listOf(true), results)
    }

    @Test
    @Config(sdk = [32])
    fun `Android versions without the permission may always post`() {
        request()

        assertNull(askedPermissions())
        assertEquals(listOf(true), results)
    }

    private fun request() {
        lateinit var ask: () -> Unit
        compose.setContent { ask = rememberNotificationPermissionRequest(onResult = results::add) }
        compose.runOnIdle { ask() }
        compose.waitForIdle()
    }

    private fun askedPermissions(): Array<String>? =
        shadowOf(compose.activity).lastRequestedPermission?.requestedPermissions
}
