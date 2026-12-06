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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories

import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.tasks.OnCanceledListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote.DefaultInAppUpdateRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote.InAppUpdateRemoteDataSource
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultInAppUpdateRepositoryTest {

    @Test
    fun `emits started when immediate update is available`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val host = hostFor(activity = activity)
        val info = updateInfo(
            availability = UpdateAvailability.UPDATE_AVAILABLE,
            immediateAllowed = true,
        )
        val remote = FakeInAppUpdateRemoteDataSource(
            onRequestUpdateInfo = { info },
            onStartImmediateUpdate = { _, _ -> true },
        )
        val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Started), results)
        assertEquals(1, remote.startCalls)
    }

    @Test
    fun `emits started when resuming an immediate update already in progress`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val host = hostFor(activity = activity)
        val info = updateInfo(
            availability = UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS,
            immediateAllowed = true,
        )
        val remote = FakeInAppUpdateRemoteDataSource(
            onRequestUpdateInfo = { info },
            onStartImmediateUpdate = { _, _ -> true },
        )
        val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Started), results)
        assertEquals(1, remote.startCalls)
    }

    @Test
    fun `emits started for an available plain activity without LifecycleOwner`() = runTest {
        val activity = plainActivity()
        val host = hostFor(activity = activity)
        val info = updateInfo(
            availability = UpdateAvailability.UPDATE_AVAILABLE,
            immediateAllowed = true,
        )
        val remote = FakeInAppUpdateRemoteDataSource(
            onRequestUpdateInfo = { info },
            onStartImmediateUpdate = { _, _ -> true },
        )
        val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Started), results)
        assertEquals(1, remote.startCalls)
    }

    @Test
    fun `emits not allowed when immediate updates are disabled`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val host = hostFor(activity = activity)
        val info = updateInfo(
            availability = UpdateAvailability.UPDATE_AVAILABLE,
            immediateAllowed = false,
        )
        val remote = FakeInAppUpdateRemoteDataSource(onRequestUpdateInfo = { info })
        val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.NotAllowed), results)
        assertEquals(0, remote.startCalls)
    }

    @Test
    fun `emits not available when no update exists`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val host = hostFor(activity = activity)
        val info = updateInfo(
            availability = UpdateAvailability.UPDATE_NOT_AVAILABLE,
            immediateAllowed = true,
        )
        val remote = FakeInAppUpdateRemoteDataSource(onRequestUpdateInfo = { info })
        val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.NotAvailable), results)
        assertEquals(0, remote.startCalls)
    }

    @Test
    fun `emits failed when update info request fails`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val host = hostFor(activity = activity)
        val remote = FakeInAppUpdateRemoteDataSource(
            onRequestUpdateInfo = { throw Exception("boom") },
        )
        val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Failed), results)
        assertEquals(0, remote.startCalls)
    }

    @Test
    fun `emits failed when launching immediate update flow fails`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val host = hostFor(activity = activity)
        val info = updateInfo(
            availability = UpdateAvailability.UPDATE_AVAILABLE,
            immediateAllowed = true,
        )
        val remote = FakeInAppUpdateRemoteDataSource(
            onRequestUpdateInfo = { info },
            onStartImmediateUpdate = { _, _ -> false },
        )
        val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Failed), results)
        assertEquals(1, remote.startCalls)
    }

    @Test
    fun `emits host unavailable and skips remote query when activity is unavailable before request`() =
        runTest {
            val remote = FakeInAppUpdateRemoteDataSource()
            val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)
            val unavailableActivities = listOf(
                plainActivity(isFinishing = true),
                plainActivity(isDestroyed = true),
                plainActivity(isChangingConfigurations = true),
            )

            unavailableActivities.forEach { activity ->
                val results = repository.requestUpdate(host = hostFor(activity = activity)).toList()
                assertEquals(listOf(InAppUpdateResult.HostUnavailable), results)
            }
            assertEquals(0, remote.requestCalls)
            assertEquals(0, remote.startCalls)
        }

    @Test
    fun `emits host unavailable without launching when activity becomes unavailable during async query`() =
        runTest {
            var isFinishingFlag = false
            val activity = mockk<Activity>(relaxed = true) {
                every { isFinishing } answers { isFinishingFlag }
                every { isDestroyed } returns false
                every { isChangingConfigurations } returns false
            }
            val info = updateInfo(
                availability = UpdateAvailability.UPDATE_AVAILABLE,
                immediateAllowed = true,
            )
            val queryGate = CompletableDeferred<AppUpdateInfo>()
            val remote = FakeInAppUpdateRemoteDataSource(
                onRequestUpdateInfo = { queryGate.await() },
            )
            val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)

            val results = mutableListOf<InAppUpdateResult>()
            val job = launch {
                repository.requestUpdate(host = hostFor(activity = activity)).toList(results)
            }
            advanceUntilIdle()

            isFinishingFlag = true
            queryGate.complete(info)
            advanceUntilIdle()

            assertTrue(job.isCompleted)
            assertEquals(listOf(InAppUpdateResult.HostUnavailable), results)
            assertEquals(0, remote.startCalls)
        }

    @Test
    fun `emits host unavailable without launching when activity leaves RESUMED before launching`() =
        runTest {
            var currentState = Lifecycle.State.RESUMED
            val lifecycle = mockk<Lifecycle> {
                every { this@mockk.currentState } answers { currentState }
            }
            val activity = mockk<Activity>(moreInterfaces = arrayOf(LifecycleOwner::class), relaxed = true) {
                every { isFinishing } returns false
                every { isDestroyed } returns false
                every { isChangingConfigurations } returns false
                every { (this@mockk as LifecycleOwner).lifecycle } returns lifecycle
            }
            val info = updateInfo(
                availability = UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS,
                immediateAllowed = true,
            )
            val queryGate = CompletableDeferred<AppUpdateInfo>()
            val remote = FakeInAppUpdateRemoteDataSource(
                onRequestUpdateInfo = { queryGate.await() },
            )
            val repository = DefaultInAppUpdateRepository(remoteDataSource = remote)

            val results = mutableListOf<InAppUpdateResult>()
            val job = launch {
                repository.requestUpdate(host = hostFor(activity = activity)).toList(results)
            }
            advanceUntilIdle()

            currentState = Lifecycle.State.STARTED
            queryGate.complete(info)
            advanceUntilIdle()

            assertTrue(job.isCompleted)
            assertEquals(listOf(InAppUpdateResult.HostUnavailable), results)
            assertEquals(0, remote.startCalls)
        }

    @Test
    fun `obsolete Play Core callback after collector cancellation does not initiate an update`() =
        runTest {
            val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
            val host = hostFor(activity = activity)
            val manager: AppUpdateManager = mockk(relaxed = true)
            val info = updateInfo(
                availability = UpdateAvailability.UPDATE_AVAILABLE,
                immediateAllowed = true,
            )
            val successSlot = slot<OnSuccessListener<AppUpdateInfo>>()
            val task = mockk<Task<AppUpdateInfo>>(relaxed = true)
            every { task.addOnSuccessListener(capture(successSlot)) } returns task
            every { task.addOnFailureListener(any()) } returns task
            every { task.addOnCanceledListener(any<OnCanceledListener>()) } returns task
            every { manager.appUpdateInfo } returns task

            val repository = DefaultInAppUpdateRepository(
                remoteDataSource = DefaultInAppUpdateRemoteDataSource(
                    appUpdateManagerFactory = { manager },
                ),
            )

            val results = mutableListOf<InAppUpdateResult>()
            val job = launch {
                repository.requestUpdate(host = host).toList(results)
            }
            advanceUntilIdle()

            job.cancel()
            advanceUntilIdle()
            successSlot.captured.onSuccess(info)
            advanceUntilIdle()

            assertTrue(results.isEmpty())
            verify(exactly = 0) {
                manager.startUpdateFlowForResult(
                    any(),
                    any<ActivityResultLauncher<IntentSenderRequest>>(),
                    any(),
                )
            }
        }

    private fun hostFor(activity: Activity): InAppUpdateHost = InAppUpdateHost(
        activity = activity,
        updateResultLauncher = mockk(relaxed = true),
    )

    private fun updateInfo(
        availability: Int,
        immediateAllowed: Boolean,
    ): AppUpdateInfo = mockk {
        every { updateAvailability() } returns availability
        every { isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns immediateAllowed
    }

    private fun plainActivity(
        isFinishing: Boolean = false,
        isDestroyed: Boolean = false,
        isChangingConfigurations: Boolean = false,
    ): Activity = mockk(relaxed = true) {
        every { this@mockk.isFinishing } returns isFinishing
        every { this@mockk.isDestroyed } returns isDestroyed
        every { this@mockk.isChangingConfigurations } returns isChangingConfigurations
    }

    private fun lifecycleActivity(
        state: Lifecycle.State,
        isFinishing: Boolean = false,
        isDestroyed: Boolean = false,
        isChangingConfigurations: Boolean = false,
    ): Activity {
        val lifecycle = mockk<Lifecycle> {
            every { currentState } returns state
        }
        return mockk<Activity>(moreInterfaces = arrayOf(LifecycleOwner::class), relaxed = true) {
            every { this@mockk.isFinishing } returns isFinishing
            every { this@mockk.isDestroyed } returns isDestroyed
            every { this@mockk.isChangingConfigurations } returns isChangingConfigurations
            every { (this@mockk as LifecycleOwner).lifecycle } returns lifecycle
        }
    }

    private class FakeInAppUpdateRemoteDataSource(
        private val onRequestUpdateInfo: suspend (Activity) -> AppUpdateInfo = {
            error("Unexpected requestUpdateInfo")
        },
        private val onStartImmediateUpdate: (InAppUpdateHost, AppUpdateInfo) -> Boolean = { _, _ ->
            true
        },
    ) : InAppUpdateRemoteDataSource {
        var requestCalls: Int = 0
        var startCalls: Int = 0

        override suspend fun requestUpdateInfo(activity: Activity): AppUpdateInfo {
            requestCalls++
            return onRequestUpdateInfo(activity)
        }

        override fun startImmediateUpdate(
            host: InAppUpdateHost,
            updateInfo: AppUpdateInfo,
        ): Boolean {
            startCalls++
            return onStartImmediateUpdate(host, updateInfo)
        }
    }
}
