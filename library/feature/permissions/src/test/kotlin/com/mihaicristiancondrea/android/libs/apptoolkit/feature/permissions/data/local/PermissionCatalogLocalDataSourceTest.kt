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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.local

import android.Manifest
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.os.Build
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.models.Permission
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [32, 33])
class PermissionCatalogLocalDataSourceTest {
    private val context = mockk<Context>()
    private val manager = mockk<PackageManager>()
    private val hostPackage = "example.app"

    @Test
    fun readsOnlyHostDeclarationsAndKeepsUnknownPermissions() = runTest {
        val camera = Manifest.permission.CAMERA
        val internet = Manifest.permission.INTERNET
        val custom = "$hostPackage.permission.SYNC"
        val unknown = "$hostPackage.permission.UNKNOWN"
        val implicit = Manifest.permission.READ_CONTACTS
        prepare(
            names = arrayOf(camera, internet, custom, unknown, camera, implicit),
            flags = intArrayOf(PackageInfo.REQUESTED_PERMISSION_GRANTED, 0, 0, 0, 0, PackageInfo.REQUESTED_PERMISSION_IMPLICIT),
        )
        every { manager.getPermissionInfo(camera, 0) } returns info(
            protection = PermissionInfo.PROTECTION_DANGEROUS,
            label = "Camera",
            description = "Take pictures",
        )
        every { manager.getPermissionInfo(internet, 0) } returns info(
            protection = PermissionInfo.PROTECTION_NORMAL,
            label = "Network",
        )
        every { manager.getPermissionInfo(custom, 0) } returns info(
            protection = PermissionInfo.PROTECTION_SIGNATURE,
            label = "Sync",
        )
        every { manager.getPermissionInfo(unknown, 0) } throws
            PackageManager.NameNotFoundException(unknown)

        val source = PermissionCatalogLocalDataSource(
            context = context,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
        )

        assertEquals(
            listOf(
                Permission(name = camera, protection = Permission.Protection.Runtime, label = "Camera", description = "Take pictures"),
                Permission(name = internet, protection = Permission.Protection.Normal, label = "Network"),
                Permission(name = custom, protection = Permission.Protection.Other, label = "Sync"),
                Permission(name = unknown, protection = Permission.Protection.Other),
            ),
            source.readPermissions(),
        )
        verify(exactly = 1) { manager.getPermissionInfo(camera, 0) }
        verify(exactly = 0) { manager.getPermissionInfo(implicit, 0) }
        verify(exactly = 0) { context.checkSelfPermission(any()) }
    }

    @Test
    fun absentDeclarationsProduceAnEmptyCatalogue() = runTest {
        prepare(names = null)
        val source = PermissionCatalogLocalDataSource(
            context = context,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
        )

        assertEquals(emptyList<Permission>(), source.readPermissions())
        verify(exactly = 0) { manager.getPermissionInfo(any(), any()) }
    }

    @Suppress("DEPRECATION")
    private fun prepare(names: Array<String>?, flags: IntArray? = null) {
        every { context.applicationContext } returns context
        every { context.packageName } returns hostPackage
        every { context.packageManager } returns manager
        val info = PackageInfo().apply {
            requestedPermissions = names
            requestedPermissionsFlags = flags
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            every {
                manager.getPackageInfo(
                    hostPackage,
                    match<PackageManager.PackageInfoFlags> { it.value == PackageManager.GET_PERMISSIONS.toLong() },
                )
            } returns info
        } else {
            every { manager.getPackageInfo(hostPackage, PackageManager.GET_PERMISSIONS) } returns info
        }
    }

    @Suppress("DEPRECATION")
    private fun info(protection: Int, label: String, description: String? = null): PermissionInfo =
        PermissionInfo().apply {
            protectionLevel = protection
            nonLocalizedLabel = label
            nonLocalizedDescription = description
        }
}
