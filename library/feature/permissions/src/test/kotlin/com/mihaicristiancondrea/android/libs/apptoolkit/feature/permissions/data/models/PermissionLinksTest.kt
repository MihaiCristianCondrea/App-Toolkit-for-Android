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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.models

import android.Manifest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PermissionLinksTest {

    @Test
    fun `Android's own permissions lead to their entry in the Android reference`() {
        assertEquals(
            "https://developer.android.com/reference/android/Manifest.permission#CAMERA",
            PermissionLinks().linkFor(permission = Manifest.permission.CAMERA),
        )
        assertEquals(
            "https://developer.android.com/reference/android/adservices/common/AdServicesPermissions#ACCESS_ADSERVICES_AD_ID",
            PermissionLinks().linkFor(permission = "android.permission.ACCESS_ADSERVICES_AD_ID"),
        )
    }

    @Test
    fun `the permissions App Toolkit's libraries add have a page, and unknown ones have none`() {
        assertEquals(
            "https://developer.android.com/google/play/billing",
            PermissionLinks().linkFor(permission = "com.android.vending.BILLING"),
        )
        assertNull(PermissionLinks().linkFor(permission = "example.app.permission.SYNC"))
    }

    @Test
    fun `an app adds a page, replaces a default one and takes one away`() {
        val links = PermissionLinks(
            links = mapOf(
                "example.app.permission.SYNC" to "https://example.com/sync",
                Manifest.permission.CAMERA to "https://example.com/camera",
                Manifest.permission.INTERNET to null,
            ),
        )

        assertEquals("https://example.com/sync", links.linkFor(permission = "example.app.permission.SYNC"))
        assertEquals("https://example.com/camera", links.linkFor(permission = Manifest.permission.CAMERA))
        assertNull(links.linkFor(permission = Manifest.permission.INTERNET))
        assertEquals(
            "https://developer.android.com/reference/android/Manifest.permission#WAKE_LOCK",
            links.linkFor(permission = Manifest.permission.WAKE_LOCK),
        )
    }
}
