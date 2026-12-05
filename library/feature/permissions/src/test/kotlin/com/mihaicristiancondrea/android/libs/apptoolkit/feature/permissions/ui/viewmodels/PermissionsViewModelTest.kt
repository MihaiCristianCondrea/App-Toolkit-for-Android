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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.viewmodels

import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.domain.models.Permission
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.domain.repositories.PermissionsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.contracts.PermissionsEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class PermissionsViewModelTest {
    @Test
    fun `a failed read can be retried and publishes the declared permissions`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val permission = Permission(
                name = "example.app.permission.SYNC",
                protection = Permission.Protection.Other,
            )
            var attempts = 0
            val repository = object : PermissionsRepository {
                override suspend fun getPermissions(): List<Permission> {
                    attempts++
                    if (attempts == 1) error("Catalogue unavailable")
                    return listOf(permission)
                }
            }

            val viewModel = PermissionsViewModel(
                repository = repository,
                telemetryRepository = FakeTelemetryRepository(),
            )
            assertEquals(Loadable.Loading, viewModel.state.value.permissions)
            runCurrent()
            assertIs<Loadable.Failed>(viewModel.state.value.permissions)

            viewModel.onEvent(event = PermissionsEvent.Load)
            viewModel.onEvent(event = PermissionsEvent.Load)
            runCurrent()

            val ready = assertIs<Loadable.Ready<*>>(viewModel.state.value.permissions)
            assertEquals(listOf(permission), ready.value)
            assertEquals(2, attempts)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `no declarations produce an empty state`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = PermissionsViewModel(
                repository = object : PermissionsRepository {
                    override suspend fun getPermissions(): List<Permission> = emptyList()
                },
                telemetryRepository = FakeTelemetryRepository(),
            )
            runCurrent()
            assertIs<Loadable.Empty>(viewModel.state.value.permissions)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
