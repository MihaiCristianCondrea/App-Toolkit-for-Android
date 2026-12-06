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
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultInAppUpdateRepositoryTest {

    private val repository = DefaultInAppUpdateRepository()

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `emits started when immediate update is available`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
        val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
        val manager = mockk<AppUpdateManager>()
        val info = mockk<AppUpdateInfo>()
        mockkStatic(AppUpdateManagerFactory::class)
        every { AppUpdateManagerFactory.create(activity) } returns manager
        every { manager.appUpdateInfo } returns successTask(info)
        every { info.updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
        every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true
        every {
            manager.startUpdateFlowForResult(info, launcher, any<AppUpdateOptions>())
        } returns true

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Started), results)
        verify(exactly = 1) {
            manager.startUpdateFlowForResult(info, launcher, any<AppUpdateOptions>())
        }
    }

    @Test
    fun `emits started when resuming an immediate update already in progress`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
        val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
        val manager = mockk<AppUpdateManager>()
        val info = mockk<AppUpdateInfo>()
        mockkStatic(AppUpdateManagerFactory::class)
        every { AppUpdateManagerFactory.create(activity) } returns manager
        every { manager.appUpdateInfo } returns successTask(info)
        every { info.updateAvailability() } returns UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
        every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true
        every {
            manager.startUpdateFlowForResult(info, launcher, any<AppUpdateOptions>())
        } returns true

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Started), results)
        verify(exactly = 1) {
            manager.startUpdateFlowForResult(info, launcher, any<AppUpdateOptions>())
        }
    }

    @Test
    fun `emits started for an available plain activity without LifecycleOwner`() = runTest {
        val activity = plainActivity()
        val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
        val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
        val manager = mockk<AppUpdateManager>()
        val info = mockk<AppUpdateInfo>()
        mockkStatic(AppUpdateManagerFactory::class)
        every { AppUpdateManagerFactory.create(activity) } returns manager
        every { manager.appUpdateInfo } returns successTask(info)
        every { info.updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
        every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true
        every {
            manager.startUpdateFlowForResult(info, launcher, any<AppUpdateOptions>())
        } returns true

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Started), results)
    }

    @Test
    fun `emits not allowed when immediate updates are disabled`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
        val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
        val manager = mockk<AppUpdateManager>()
        val info = mockk<AppUpdateInfo>()
        mockkStatic(AppUpdateManagerFactory::class)
        every { AppUpdateManagerFactory.create(activity) } returns manager
        every { manager.appUpdateInfo } returns successTask(info)
        every { info.updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
        every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns false

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.NotAllowed), results)
    }

    @Test
    fun `emits not available when no update exists`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
        val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
        val manager = mockk<AppUpdateManager>()
        val info = mockk<AppUpdateInfo>()
        mockkStatic(AppUpdateManagerFactory::class)
        every { AppUpdateManagerFactory.create(activity) } returns manager
        every { manager.appUpdateInfo } returns successTask(info)
        every { info.updateAvailability() } returns UpdateAvailability.UPDATE_NOT_AVAILABLE
        every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.NotAvailable), results)
    }

    @Test
    fun `emits failed when update info request fails`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
        val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
        val manager = mockk<AppUpdateManager>()
        mockkStatic(AppUpdateManagerFactory::class)
        every { AppUpdateManagerFactory.create(activity) } returns manager
        every { manager.appUpdateInfo } returns failureTask(Exception("boom"))

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Failed), results)
    }

    @Test
    fun `emits failed when launching immediate update flow fails`() = runTest {
        val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
        val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
        val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
        val manager = mockk<AppUpdateManager>()
        val info = mockk<AppUpdateInfo>()
        mockkStatic(AppUpdateManagerFactory::class)
        every { AppUpdateManagerFactory.create(activity) } returns manager
        every { manager.appUpdateInfo } returns successTask(info)
        every { info.updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
        every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true
        every {
            manager.startUpdateFlowForResult(info, launcher, any<AppUpdateOptions>())
        } returns false

        val results = repository.requestUpdate(host = host).toList()

        assertEquals(listOf(InAppUpdateResult.Failed), results)
    }

    @Test
    fun `emits host unavailable and skips Play Core when activity is unavailable before request`() =
        runTest {
            mockkStatic(AppUpdateManagerFactory::class)
            val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
            val unavailableActivities = listOf(
                plainActivity(isFinishing = true),
                plainActivity(isDestroyed = true),
                plainActivity(isChangingConfigurations = true),
            )

            unavailableActivities.forEach { activity ->
                val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)

                val results = repository.requestUpdate(host = host).toList()

                assertEquals(listOf(InAppUpdateResult.HostUnavailable), results)
            }
            verify(exactly = 0) { AppUpdateManagerFactory.create(any()) }
        }

    @Test
    fun `emits host unavailable without launching when activity becomes unavailable during async update info query`() =
        runTest {
            var isFinishingFlag = false
            val activity = mockk<Activity>(relaxed = true) {
                every { isFinishing } answers { isFinishingFlag }
                every { isDestroyed } returns false
                every { isChangingConfigurations } returns false
            }
            val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
            val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
            val manager = mockk<AppUpdateManager>()
            val info = mockk<AppUpdateInfo>()
            val successSlot = slot<OnSuccessListener<AppUpdateInfo>>()
            val task = deferredTask(successSlot = successSlot)
            mockkStatic(AppUpdateManagerFactory::class)
            every { AppUpdateManagerFactory.create(activity) } returns manager
            every { manager.appUpdateInfo } returns task
            every { info.updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
            every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true

            val results = mutableListOf<InAppUpdateResult>()
            val job = launch {
                repository.requestUpdate(host = host).toList(results)
            }
            advanceUntilIdle()

            isFinishingFlag = true
            successSlot.captured.onSuccess(info)
            advanceUntilIdle()

            assertTrue(job.isCompleted)
            assertEquals(listOf(InAppUpdateResult.HostUnavailable), results)
            verify(exactly = 0) {
                manager.startUpdateFlowForResult(any(), any<ActivityResultLauncher<IntentSenderRequest>>(), any())
            }
        }

    @Test
    fun `emits host unavailable without launching when activity leaves RESUMED state before launching update flow`() =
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
            val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
            val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
            val manager = mockk<AppUpdateManager>()
            val info = mockk<AppUpdateInfo>()
            val successSlot = slot<OnSuccessListener<AppUpdateInfo>>()
            val task = deferredTask(successSlot = successSlot)
            mockkStatic(AppUpdateManagerFactory::class)
            every { AppUpdateManagerFactory.create(activity) } returns manager
            every { manager.appUpdateInfo } returns task
            every { info.updateAvailability() } returns UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true

            val results = mutableListOf<InAppUpdateResult>()
            val job = launch {
                repository.requestUpdate(host = host).toList(results)
            }
            advanceUntilIdle()

            currentState = Lifecycle.State.STARTED
            successSlot.captured.onSuccess(info)
            advanceUntilIdle()

            assertTrue(job.isCompleted)
            assertEquals(listOf(InAppUpdateResult.HostUnavailable), results)
            verify(exactly = 0) {
                manager.startUpdateFlowForResult(any(), any<ActivityResultLauncher<IntentSenderRequest>>(), any())
            }
        }

    @Test
    fun `ignores Play Core response after collector cancellation without launching update flow`() =
        runTest {
            val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
            val launcher = mockk<ActivityResultLauncher<IntentSenderRequest>>(relaxed = true)
            val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
            val manager = mockk<AppUpdateManager>()
            val info = mockk<AppUpdateInfo>()
            val successSlot = slot<OnSuccessListener<AppUpdateInfo>>()
            val task = deferredTask(successSlot = successSlot)
            mockkStatic(AppUpdateManagerFactory::class)
            every { AppUpdateManagerFactory.create(activity) } returns manager
            every { manager.appUpdateInfo } returns task
            every { info.updateAvailability() } returns UpdateAvailability.UPDATE_AVAILABLE
            every { info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) } returns true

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
                manager.startUpdateFlowForResult(any(), any<ActivityResultLauncher<IntentSenderRequest>>(), any())
            }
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

    private fun <T> deferredTask(successSlot: io.mockk.CapturingSlot<OnSuccessListener<T>>): Task<T> {
        val task = mockk<Task<T>>(relaxed = true)
        every { task.addOnSuccessListener(capture(successSlot)) } returns task
        every { task.addOnFailureListener(any()) } returns task
        return task
    }

    private fun <T> successTask(result: T): Task<T> {
        val task = mockk<Task<T>>(relaxed = true)
        every { task.addOnSuccessListener(any()) } answers {
            firstArg<OnSuccessListener<T>>().onSuccess(result)
            task
        }
        every { task.addOnFailureListener(any()) } returns task
        return task
    }

    private fun <T> failureTask(exception: Exception): Task<T> {
        val task = mockk<Task<T>>(relaxed = true)
        every { task.addOnSuccessListener(any()) } returns task
        every { task.addOnFailureListener(any()) } answers {
            firstArg<OnFailureListener>().onFailure(exception)
            task
        }
        return task
    }
}
