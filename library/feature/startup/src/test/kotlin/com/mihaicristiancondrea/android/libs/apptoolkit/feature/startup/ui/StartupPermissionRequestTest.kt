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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.StartupPermissions
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.effects.pendingStartupPermissions
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

@Suppress("DEPRECATION")
class StartupPermissionRequestTest {
    @Test
    fun `the optional configuration requests nothing by default`() = runTest {
        val dispatchers = mockk<DispatcherProvider>()
        val pending = pendingStartupPermissions(
            context = mockk<Context>(),
            configuration = StartupPermissions(),
            dispatchers = dispatchers,
        )

        assertEquals(emptyList(), pending)
    }

    @Test
    fun `only declared available ungranted runtime permissions reach the launcher`() = runTest {
        val manager = mockk<PackageManager>()
        val context = mockk<Context>()
        every { context.packageName } returns "example.app"
        every { context.packageManager } returns manager
        val dispatchers = mockk<DispatcherProvider>()
        every { dispatchers.io } returns StandardTestDispatcher(scheduler = testScheduler)

        val notification = Manifest.permission.POST_NOTIFICATIONS
        val camera = Manifest.permission.CAMERA
        val microphone = Manifest.permission.RECORD_AUDIO
        val granted = Manifest.permission.READ_CONTACTS
        val undeclared = Manifest.permission.ACCESS_COARSE_LOCATION
        val normal = Manifest.permission.INTERNET
        val packageInfo = mockk<PackageInfo>().apply {
            requestedPermissions = arrayOf(camera, granted, notification, normal, microphone)
            requestedPermissionsFlags = intArrayOf(0, PackageInfo.REQUESTED_PERMISSION_GRANTED, 0, 0, 0)
        }

        every { manager.getPackageInfo("example.app", PackageManager.GET_PERMISSIONS) } returns packageInfo
        val dangerousInfo = mockk<PermissionInfo>().apply {
            protectionLevel = PermissionInfo.PROTECTION_DANGEROUS
        }
        val normalInfo = mockk<PermissionInfo>().apply {
            protectionLevel = PermissionInfo.PROTECTION_NORMAL
        }
        every { manager.getPermissionInfo(camera, 0) } returns dangerousInfo
        every { manager.getPermissionInfo(microphone, 0) } returns dangerousInfo
        every { manager.getPermissionInfo(normal, 0) } returns normalInfo
        every { manager.getPermissionInfo(notification, 0) } throws
            mockk<PackageManager.NameNotFoundException>()

        val pending = pendingStartupPermissions(
            context = context,
            configuration = StartupPermissions(
                permissions = listOf(notification, microphone, granted, undeclared, camera, normal, camera),
            ),
            dispatchers = dispatchers,
        )

        assertEquals(listOf(microphone, camera), pending)
    }
}
