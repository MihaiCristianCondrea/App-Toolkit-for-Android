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
package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.local

import android.Manifest
import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.PermissionStatus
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

/** Runs from API 33, where the manifest is read through the `PackageInfoFlags` overload. */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [33, 36])
class PackageManagerPermissionStatusDataSourceTest {
    private val context = mockk<Context>()
    private val manager = mockk<PackageManager>()

    private val camera = Manifest.permission.CAMERA
    private val contacts = Manifest.permission.READ_CONTACTS
    private val internet = Manifest.permission.INTERNET
    private val location = Manifest.permission.ACCESS_COARSE_LOCATION
    private val unknown = "example.permission.UNKNOWN"

    private fun permissionInfo(protection: Int) = PermissionInfo().apply { protectionLevel = protection }

    private fun prepare(declared: Array<String>?) {
        every { context.applicationContext } returns context
        every { context.packageName } returns "example.app"
        every { context.packageManager } returns manager
        every { manager.getPackageInfo("example.app", any<PackageManager.PackageInfoFlags>()) } returns
            PackageInfo().apply { requestedPermissions = declared }
        every { context.checkSelfPermission(any()) } returns PackageManager.PERMISSION_DENIED
        every { context.checkSelfPermission(contacts) } returns PackageManager.PERMISSION_GRANTED
        every { manager.getPermissionInfo(camera, 0) } returns permissionInfo(PermissionInfo.PROTECTION_DANGEROUS)
        every { manager.getPermissionInfo(contacts, 0) } returns permissionInfo(PermissionInfo.PROTECTION_DANGEROUS)
        every { manager.getPermissionInfo(location, 0) } returns permissionInfo(PermissionInfo.PROTECTION_DANGEROUS)
        every { manager.getPermissionInfo(internet, 0) } returns permissionInfo(PermissionInfo.PROTECTION_NORMAL)
        every { manager.getPermissionInfo(unknown, 0) } throws PackageManager.NameNotFoundException(unknown)
    }

    @Test
    fun readsDeclarationGrantAndProtectionInRequestOrder() = runTest {
        prepare(declared = arrayOf(camera, contacts, internet, unknown))
        val dataSource = PackageManagerPermissionStatusDataSource(
            context = context,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
        )

        val statuses = dataSource.statusesOf(listOf(unknown, location, contacts, internet, camera))

        assertEquals(
            listOf(
                PermissionStatus(name = unknown, isDeclared = true, isGranted = false, isRuntime = false),
                PermissionStatus(name = location, isDeclared = false, isGranted = false, isRuntime = true),
                PermissionStatus(name = contacts, isDeclared = true, isGranted = true, isRuntime = true),
                PermissionStatus(name = internet, isDeclared = true, isGranted = false, isRuntime = false),
                PermissionStatus(name = camera, isDeclared = true, isGranted = false, isRuntime = true),
            ),
            statuses,
        )
    }

    @Test
    fun aMissingPackageOrManifestDeclaresNothing() = runTest {
        prepare(declared = null)
        val dataSource = PackageManagerPermissionStatusDataSource(
            context = context,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
        )
        assertEquals(false, dataSource.statusesOf(listOf(camera)).single().isDeclared)

        every { manager.getPackageInfo("example.app", any<PackageManager.PackageInfoFlags>()) } throws
            PackageManager.NameNotFoundException("example.app")
        assertEquals(false, dataSource.statusesOf(listOf(camera)).single().isDeclared)
    }

    @Test
    fun anEmptyRequestReadsNothing() = runTest {
        prepare(declared = arrayOf(camera))
        val dataSource = PackageManagerPermissionStatusDataSource(
            context = context,
            dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler)),
        )

        assertEquals(emptyList<PermissionStatus>(), dataSource.statusesOf(emptyList()))
        verify(exactly = 0) { manager.getPackageInfo(any<String>(), any<PackageManager.PackageInfoFlags>()) }
    }
}
