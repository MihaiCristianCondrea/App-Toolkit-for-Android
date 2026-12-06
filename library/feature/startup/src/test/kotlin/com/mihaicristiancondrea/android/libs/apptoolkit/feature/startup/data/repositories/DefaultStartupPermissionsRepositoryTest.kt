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
package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.local.PermissionStatusDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.PermissionStatus
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.StartupPermissions
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class DefaultStartupPermissionsRepositoryTest {

    private class FakePermissionStatusDataSource(
        private val statuses: Map<String, PermissionStatus> = emptyMap(),
    ) : PermissionStatusDataSource {
        val requests = mutableListOf<List<String>>()

        override suspend fun statusesOf(permissions: List<String>): List<PermissionStatus> {
            requests += permissions
            return permissions.map { name -> statuses.getValue(name) }
        }
    }

    @Test
    fun `the default configuration requests nothing and reads no statuses`() = runTest {
        val dataSource = FakePermissionStatusDataSource()
        val repository = DefaultStartupPermissionsRepository(
            configuration = StartupPermissions(),
            dataSource = dataSource,
        )

        assertEquals(emptyList(), repository.requestablePermissions())
        assertEquals(emptyList(), dataSource.requests)
    }

    @Test
    fun `only declared ungranted runtime permissions are requestable, in request order`() = runTest {
        val statuses = listOf(
            PermissionStatus(name = "notification", isDeclared = true, isGranted = false, isRuntime = false),
            PermissionStatus(name = "microphone", isDeclared = true, isGranted = false, isRuntime = true),
            PermissionStatus(name = "granted", isDeclared = true, isGranted = true, isRuntime = true),
            PermissionStatus(name = "undeclared", isDeclared = false, isGranted = false, isRuntime = true),
            PermissionStatus(name = "camera", isDeclared = true, isGranted = false, isRuntime = true),
            PermissionStatus(name = "normal", isDeclared = true, isGranted = true, isRuntime = false),
        ).associateBy(PermissionStatus::name)
        val dataSource = FakePermissionStatusDataSource(statuses = statuses)
        val repository = DefaultStartupPermissionsRepository(
            configuration = StartupPermissions(
                permissions = listOf("notification", "microphone", "granted", "undeclared", "camera", "normal", "camera"),
            ),
            dataSource = dataSource,
        )

        assertEquals(listOf("microphone", "camera"), repository.requestablePermissions())
        assertEquals(
            listOf(listOf("notification", "microphone", "granted", "undeclared", "camera", "normal")),
            dataSource.requests,
        )
    }
}
