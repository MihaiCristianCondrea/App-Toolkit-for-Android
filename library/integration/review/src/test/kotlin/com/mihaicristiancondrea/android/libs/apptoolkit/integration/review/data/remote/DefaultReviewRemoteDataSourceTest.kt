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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.remote

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.tasks.OnCanceledListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManager
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import io.mockk.CapturingSlot
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.async
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.coroutines.CoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultReviewRemoteDataSourceTest {

    @BeforeEach
    fun stubLogs() {
        mockkStatic(Log::class)
        every { Log.w(any(), any(), any()) } returns 0
    }

    @AfterEach
    fun unstubLogs() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `isReviewAvailable prepares on io and launchReview reuses prepared ReviewInfo on main`() =
        runTest {
            val reviewInfo: ReviewInfo = mockk()
            var checkedPlayOnIo = false
            var requestedOnIo = false
            var launchedOnMain = false
            lateinit var harness: Harness
            val manager: ReviewManager = mockk {
                every { requestReviewFlow() } answers {
                    requestedOnIo = harness.ioDispatcher.isExecuting
                    successTask(reviewInfo)
                }
                every { launchReviewFlow(any(), reviewInfo) } answers {
                    launchedOnMain = harness.mainDispatcher.isExecuting
                    successTask(null)
                }
            }
            harness = createHarness(
                manager = manager,
                isPlayStoreAvailable = {
                    checkedPlayOnIo = harness.ioDispatcher.isExecuting
                    true
                },
            )
            val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)

            val available = harness.dataSource.isReviewAvailable(activity = activity)
            val launched = withContext(context = harness.dispatchers.io) {
                harness.dataSource.launchReview(activity = activity)
            }

            assertTrue(available)
            assertTrue(launched)
            assertTrue(checkedPlayOnIo)
            assertTrue(requestedOnIo)
            assertTrue(launchedOnMain)
            verify(exactly = 1) { manager.requestReviewFlow() }
            verify(exactly = 1) { manager.launchReviewFlow(activity, reviewInfo) }
        }

    @Test
    fun `isReviewAvailable rejects unavailable or non-resumed activities without calling Play`() =
        runTest {
            var playStoreChecked = false
            val manager: ReviewManager = mockk(relaxed = true)
            val harness = createHarness(
                manager = manager,
                isPlayStoreAvailable = {
                    playStoreChecked = true
                    true
                },
            )
            val unavailableActivities = listOf(
                plainActivity(isFinishing = true),
                plainActivity(isDestroyed = true),
                plainActivity(isChangingConfigurations = true),
                lifecycleActivity(state = Lifecycle.State.STARTED),
            )

            unavailableActivities.forEach { activity ->
                assertFalse(harness.dataSource.isReviewAvailable(activity = activity))
            }
            assertFalse(playStoreChecked)
            verify(exactly = 0) { manager.requestReviewFlow() }
        }

    @Test
    fun `isReviewAvailable discards ReviewInfo when activity leaves RESUMED while suspended`() =
        runTest {
            var currentState = Lifecycle.State.RESUMED
            val activity = mutableLifecycleActivity(stateProvider = { currentState })
            val staleInfo: ReviewInfo = mockk()
            val freshInfo: ReviewInfo = mockk()
            val successSlot = slot<OnSuccessListener<ReviewInfo>>()
            var requestCount = 0
            val manager: ReviewManager = mockk {
                every { requestReviewFlow() } answers {
                    if (requestCount++ == 0) {
                        deferredTask(successSlot = successSlot)
                    } else {
                        successTask(freshInfo)
                    }
                }
                every { launchReviewFlow(activity, freshInfo) } returns successTask(null)
            }
            val harness = createHarness(manager = manager)

            val availabilityJob = async { harness.dataSource.isReviewAvailable(activity = activity) }
            advanceUntilIdle()

            currentState = Lifecycle.State.STARTED
            successSlot.captured.onSuccess(staleInfo)
            advanceUntilIdle()

            assertFalse(availabilityJob.await())

            currentState = Lifecycle.State.RESUMED
            val launched = harness.dataSource.launchReview(activity = activity)
            assertTrue(launched)
            verify(exactly = 2) { manager.requestReviewFlow() }
            verify(exactly = 1) { manager.launchReviewFlow(activity, freshInfo) }
            verify(exactly = 0) { manager.launchReviewFlow(activity, staleInfo) }
        }

    @Test
    fun `launchReview skips launching when activity becomes unavailable before or during request`() =
        runTest {
            var isFinishingFlag = false
            val activity = mockk<Activity>(relaxed = true) {
                every { applicationContext } returns mockk(relaxed = true)
                every { isFinishing } answers { isFinishingFlag }
                every { isDestroyed } returns false
                every { isChangingConfigurations } returns false
            }
            val reviewInfo: ReviewInfo = mockk()
            val successSlot = slot<OnSuccessListener<ReviewInfo>>()
            val manager: ReviewManager = mockk(relaxed = true) {
                every { requestReviewFlow() } returns deferredTask(successSlot = successSlot)
            }
            val harness = createHarness(manager = manager)

            val launchJob = async { harness.dataSource.launchReview(activity = activity) }
            advanceUntilIdle()

            isFinishingFlag = true
            successSlot.captured.onSuccess(reviewInfo)
            advanceUntilIdle()

            assertFalse(launchJob.await())
            verify(exactly = 0) { manager.launchReviewFlow(any(), any()) }
        }

    @Test
    fun `single-use prepared ReviewInfo cannot be reused by concurrent launchReview calls`() =
        runTest {
            val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
            val firstInfo: ReviewInfo = mockk()
            val secondInfo: ReviewInfo = mockk()
            val firstLaunchSlot = slot<OnSuccessListener<Void?>>()
            val launchedInfos = mutableListOf<ReviewInfo>()
            var requestCount = 0
            val manager: ReviewManager = mockk {
                every { requestReviewFlow() } answers {
                    if (requestCount++ == 0) successTask(firstInfo) else successTask(secondInfo)
                }
                every { launchReviewFlow(activity, any()) } answers {
                    val info = secondArg<ReviewInfo>()
                    launchedInfos += info
                    if (info === firstInfo) {
                        deferredTask(successSlot = firstLaunchSlot)
                    } else {
                        successTask(null)
                    }
                }
            }
            val harness = createHarness(manager = manager)

            assertTrue(harness.dataSource.isReviewAvailable(activity = activity))

            val firstLaunch = async { harness.dataSource.launchReview(activity = activity) }
            val secondLaunch = async { harness.dataSource.launchReview(activity = activity) }
            advanceUntilIdle()

            assertEquals(listOf(firstInfo), launchedInfos)

            firstLaunchSlot.captured.onSuccess(null)
            advanceUntilIdle()

            assertTrue(firstLaunch.await())
            assertTrue(secondLaunch.await())
            assertEquals(listOf(firstInfo, secondInfo), launchedInfos)
            verify(exactly = 2) { manager.requestReviewFlow() }
        }

    @Test
    fun `cancellation during requestReviewFlow ignores late callback and caches no ReviewInfo`() =
        runTest {
            val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
            val lateInfo: ReviewInfo = mockk()
            val freshInfo: ReviewInfo = mockk()
            val successSlot = slot<OnSuccessListener<ReviewInfo>>()
            var requestCount = 0
            val manager: ReviewManager = mockk {
                every { requestReviewFlow() } answers {
                    if (requestCount++ == 0) {
                        deferredTask(successSlot = successSlot)
                    } else {
                        successTask(freshInfo)
                    }
                }
                every { launchReviewFlow(activity, freshInfo) } returns successTask(null)
            }
            val harness = createHarness(manager = manager)

            val job = async(start = CoroutineStart.UNDISPATCHED) {
                harness.dataSource.isReviewAvailable(activity = activity)
            }
            advanceUntilIdle()

            job.cancel()
            job.join()
            successSlot.captured.onSuccess(lateInfo)
            advanceUntilIdle()

            assertTrue(job.isCancelled)
            assertTrue(harness.dataSource.launchReview(activity = activity))
            verify(exactly = 1) { manager.launchReviewFlow(activity, freshInfo) }
            verify(exactly = 0) { manager.launchReviewFlow(activity, lateInfo) }
        }

    @Test
    fun `duplicate SDK callbacks on review tasks preserve first result without crashing`() =
        runTest {
            val activity = lifecycleActivity(state = Lifecycle.State.RESUMED)
            val firstInfo: ReviewInfo = mockk()
            val duplicateInfo: ReviewInfo = mockk()
            val duplicateRequestTask = mockk<Task<ReviewInfo>>(relaxed = true)
            every { duplicateRequestTask.addOnSuccessListener(any()) } answers {
                val listener = firstArg<OnSuccessListener<ReviewInfo>>()
                listener.onSuccess(firstInfo)
                listener.onSuccess(duplicateInfo)
                duplicateRequestTask
            }
            every { duplicateRequestTask.addOnFailureListener(any()) } answers {
                firstArg<OnFailureListener>().onFailure(IllegalStateException("late error"))
                duplicateRequestTask
            }
            val manager: ReviewManager = mockk {
                every { requestReviewFlow() } returns duplicateRequestTask
                every { launchReviewFlow(activity, firstInfo) } returns successTask(null)
            }
            val harness = createHarness(manager = manager)

            assertTrue(harness.dataSource.isReviewAvailable(activity = activity))
            assertTrue(harness.dataSource.launchReview(activity = activity))
            verify(exactly = 1) { manager.launchReviewFlow(activity, firstInfo) }
            verify(exactly = 0) { manager.launchReviewFlow(activity, duplicateInfo) }
        }

    private fun TestScope.createHarness(
        manager: ReviewManager,
        isPlayStoreAvailable: (Context) -> Boolean = { true },
    ): Harness {
        val baseDispatcher = StandardTestDispatcher(scheduler = testScheduler)
        val ioDispatcher = TrackingDispatcher(delegate = baseDispatcher)
        val mainDispatcher = TrackingDispatcher(delegate = baseDispatcher)
        val dispatchers = object : DispatcherProvider {
            override val io: CoroutineDispatcher = ioDispatcher
            override val default: CoroutineDispatcher = baseDispatcher
            override val main: CoroutineDispatcher = mainDispatcher
            override val unconfined: CoroutineDispatcher = baseDispatcher
        }
        val dataSource = DefaultReviewRemoteDataSource(
            dispatchers = dispatchers,
            reviewManagerFactory = { manager },
            isPlayStoreAvailable = isPlayStoreAvailable,
        )
        return Harness(
            dataSource = dataSource,
            dispatchers = dispatchers,
            ioDispatcher = ioDispatcher,
            mainDispatcher = mainDispatcher,
        )
    }

    private fun plainActivity(
        isFinishing: Boolean = false,
        isDestroyed: Boolean = false,
        isChangingConfigurations: Boolean = false,
    ): Activity = mockk(relaxed = true) {
        every { applicationContext } returns mockk(relaxed = true)
        every { this@mockk.isFinishing } returns isFinishing
        every { this@mockk.isDestroyed } returns isDestroyed
        every { this@mockk.isChangingConfigurations } returns isChangingConfigurations
    }

    private fun lifecycleActivity(state: Lifecycle.State): Activity =
        mutableLifecycleActivity(stateProvider = { state })

    private fun mutableLifecycleActivity(stateProvider: () -> Lifecycle.State): Activity {
        val lifecycle: Lifecycle = mockk {
            every { currentState } answers { stateProvider() }
        }
        return mockk<Activity>(moreInterfaces = arrayOf(LifecycleOwner::class), relaxed = true) {
            every { applicationContext } returns mockk(relaxed = true)
            every { isFinishing } returns false
            every { isDestroyed } returns false
            every { isChangingConfigurations } returns false
            every { (this@mockk as LifecycleOwner).lifecycle } returns lifecycle
        }
    }

    private fun <T> deferredTask(successSlot: CapturingSlot<OnSuccessListener<T>>): Task<T> {
        val task = mockk<Task<T>>(relaxed = true)
        every { task.addOnSuccessListener(capture(successSlot)) } returns task
        every { task.addOnFailureListener(any()) } returns task
        every { task.addOnCanceledListener(any<OnCanceledListener>()) } returns task
        return task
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

    private class Harness(
        val dataSource: DefaultReviewRemoteDataSource,
        val dispatchers: DispatcherProvider,
        val ioDispatcher: TrackingDispatcher,
        val mainDispatcher: TrackingDispatcher,
    )

    private class TrackingDispatcher(
        private val delegate: CoroutineDispatcher,
    ) : CoroutineDispatcher() {
        private val active = ThreadLocal.withInitial { false }

        val isExecuting: Boolean
            get() = active.get() == true

        override fun dispatch(context: CoroutineContext, block: Runnable) {
            delegate.dispatch(
                context = context,
                block = {
                    val previous = active.get() == true
                    active.set(true)
                    try {
                        block.run()
                    } finally {
                        active.set(previous)
                    }
                },
            )
        }
    }
}
