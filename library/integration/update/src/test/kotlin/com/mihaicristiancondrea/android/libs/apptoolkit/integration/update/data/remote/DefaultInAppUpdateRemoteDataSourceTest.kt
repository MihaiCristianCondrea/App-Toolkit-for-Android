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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote

import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.tasks.OnCanceledListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultInAppUpdateRemoteDataSourceTest {

    @Test
    fun `requestUpdateInfo returns AppUpdateInfo on success`() = runTest {
        val activity: Activity = mockk(relaxed = true)
        val info: AppUpdateInfo = mockk()
        val manager: AppUpdateManager = mockk {
            every { appUpdateInfo } returns successTask(info)
        }
        val dataSource = DefaultInAppUpdateRemoteDataSource(appUpdateManagerFactory = { manager })

        val result = dataSource.requestUpdateInfo(activity = activity)

        assertSame(info, result)
    }

    @Test
    fun `requestUpdateInfo propagates task failure`() = runTest {
        val activity: Activity = mockk(relaxed = true)
        val failure = IllegalStateException("play error")
        val manager: AppUpdateManager = mockk {
            every { appUpdateInfo } returns failureTask(failure)
        }
        val dataSource = DefaultInAppUpdateRemoteDataSource(appUpdateManagerFactory = { manager })

        val thrown = assertFailsWith<IllegalStateException> {
            dataSource.requestUpdateInfo(activity = activity)
        }

        assertEquals("play error", thrown.message)
    }

    @Test
    fun `requestUpdateInfo cancels when Play task cancels`() = runTest {
        val activity: Activity = mockk(relaxed = true)
        val task = mockk<Task<AppUpdateInfo>>(relaxed = true)
        every { task.addOnSuccessListener(any()) } returns task
        every { task.addOnFailureListener(any()) } returns task
        every { task.addOnCanceledListener(any<OnCanceledListener>()) } answers {
            firstArg<OnCanceledListener>().onCanceled()
            task
        }
        val manager: AppUpdateManager = mockk {
            every { appUpdateInfo } returns task
        }
        val dataSource = DefaultInAppUpdateRemoteDataSource(appUpdateManagerFactory = { manager })

        assertFailsWith<CancellationException> {
            dataSource.requestUpdateInfo(activity = activity)
        }
    }

    @Test
    fun `requestUpdateInfo ignores late callbacks after coroutine cancellation`() = runTest {
        val activity: Activity = mockk(relaxed = true)
        val info: AppUpdateInfo = mockk()
        val successSlot = slot<OnSuccessListener<AppUpdateInfo>>()
        val failureSlot = slot<OnFailureListener>()
        val task = mockk<Task<AppUpdateInfo>>(relaxed = true)
        every { task.addOnSuccessListener(capture(successSlot)) } returns task
        every { task.addOnFailureListener(capture(failureSlot)) } returns task
        every { task.addOnCanceledListener(any<OnCanceledListener>()) } returns task
        val manager: AppUpdateManager = mockk {
            every { appUpdateInfo } returns task
        }
        val dataSource = DefaultInAppUpdateRemoteDataSource(appUpdateManagerFactory = { manager })

        val deferred = async(start = CoroutineStart.UNDISPATCHED) {
            dataSource.requestUpdateInfo(activity = activity)
        }
        deferred.cancel()
        deferred.join()

        successSlot.captured.onSuccess(info)
        failureSlot.captured.onFailure(IllegalStateException("late failure"))
        advanceUntilIdle()

        assertTrue(deferred.isCancelled)
    }

    @Test
    fun `requestUpdateInfo ignores duplicate SDK callbacks`() = runTest {
        val activity: Activity = mockk(relaxed = true)
        val firstInfo: AppUpdateInfo = mockk()
        val duplicateInfo: AppUpdateInfo = mockk()
        val task = mockk<Task<AppUpdateInfo>>(relaxed = true)
        every { task.addOnSuccessListener(any()) } answers {
            val listener = firstArg<OnSuccessListener<AppUpdateInfo>>()
            listener.onSuccess(firstInfo)
            listener.onSuccess(duplicateInfo)
            task
        }
        every { task.addOnFailureListener(any()) } answers {
            firstArg<OnFailureListener>().onFailure(IllegalStateException("late failure"))
            task
        }
        every { task.addOnCanceledListener(any<OnCanceledListener>()) } returns task
        val manager: AppUpdateManager = mockk {
            every { appUpdateInfo } returns task
        }
        val dataSource = DefaultInAppUpdateRemoteDataSource(appUpdateManagerFactory = { manager })

        val result = dataSource.requestUpdateInfo(activity = activity)

        assertSame(firstInfo, result)
    }

    @Test
    fun `startImmediateUpdate passes immediate options and maps thrown exceptions to false`() {
        val activity: Activity = mockk(relaxed = true)
        val launcher: ActivityResultLauncher<IntentSenderRequest> = mockk(relaxed = true)
        val host = InAppUpdateHost(activity = activity, updateResultLauncher = launcher)
        val info: AppUpdateInfo = mockk()
        val optionsSlot = slot<AppUpdateOptions>()
        val manager: AppUpdateManager = mockk {
            every {
                startUpdateFlowForResult(info, launcher, capture(optionsSlot))
            } returns true
        }
        val dataSource = DefaultInAppUpdateRemoteDataSource(appUpdateManagerFactory = { manager })

        assertTrue(dataSource.startImmediateUpdate(host = host, updateInfo = info))
        assertEquals(AppUpdateType.IMMEDIATE, optionsSlot.captured.appUpdateType())

        every {
            manager.startUpdateFlowForResult(info, launcher, any<AppUpdateOptions>())
        } throws IllegalStateException("launcher failed")

        assertFalse(dataSource.startImmediateUpdate(host = host, updateInfo = info))
    }

    private fun <T> successTask(result: T): Task<T> {
        val task = mockk<Task<T>>(relaxed = true)
        every { task.addOnSuccessListener(any()) } answers {
            firstArg<OnSuccessListener<T>>().onSuccess(result)
            task
        }
        every { task.addOnFailureListener(any()) } returns task
        every { task.addOnCanceledListener(any<OnCanceledListener>()) } returns task
        return task
    }

    private fun <T> failureTask(exception: Exception): Task<T> {
        val task = mockk<Task<T>>(relaxed = true)
        every { task.addOnSuccessListener(any()) } returns task
        every { task.addOnFailureListener(any()) } answers {
            firstArg<OnFailureListener>().onFailure(exception)
            task
        }
        every { task.addOnCanceledListener(any<OnCanceledListener>()) } returns task
        return task
    }
}
