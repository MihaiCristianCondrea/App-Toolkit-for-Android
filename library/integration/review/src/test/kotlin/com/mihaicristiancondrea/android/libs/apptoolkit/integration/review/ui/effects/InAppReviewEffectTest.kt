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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.effects

import android.app.Activity
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories.ReviewRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.analytics.InAppReviewAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.compositions.LocalRequestInAppReview
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.InAppUpdateRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.compositions.LocalInAppUpdateRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.effects.InAppUpdateEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class InAppReviewEffectTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val telemetry = FakeTelemetryRepository()

    @Test
    fun `missing review binding is a safe no-op`() {
        compose.setContent {
            CompositionLocalProvider(
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect()
            }
        }
        compose.waitForIdle()

        assertTrue(telemetry.loggedEvents.isEmpty())
        assertTrue(telemetry.breadcrumbs.isEmpty())
    }

    @Test
    fun `default automatic review requests once per session and logs launched analytics`() {
        val fakeRepo = FakeReviewRepository(sessionCount = 3, hasPrompted = false, available = true, launchResult = true)
        val useCase = RequestInAppReviewUseCase(reviewRepository = fakeRepo)
        var recompositionTrigger by mutableIntStateOf(value = 0)

        compose.setContent {
            CompositionLocalProvider(
                LocalRequestInAppReview provides useCase,
                LocalTelemetry provides telemetry,
            ) {
                recompositionTrigger.let { InAppReviewEffect() }
            }
        }
        compose.waitForIdle()

        assertEquals(1, fakeRepo.launchCalls)
        assertEquals(1, fakeRepo.incrementCalls)
        assertTrue(fakeRepo.promptedValue)

        // Repeated recompositions and resumes within the same session must not request again.
        recompositionTrigger++
        compose.waitForIdle()
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()

        assertEquals(1, fakeRepo.launchCalls)
        assertEquals(1, fakeRepo.incrementCalls)

        val reviewEvents = telemetry.loggedEvents.filter { it.name == InAppReviewAnalytics.EVENT }
        assertEquals(1, reviewEvents.size)
        assertEquals(
            InAppReviewAnalytics.Triggers.AUTOMATIC,
            (reviewEvents.single().params.getValue(InAppReviewAnalytics.Params.TRIGGER) as AnalyticsValue.Str).value,
        )
        assertEquals(
            "launched",
            (reviewEvents.single().params.getValue(InAppReviewAnalytics.Params.OUTCOME) as AnalyticsValue.Str).value,
        )
        assertTrue(telemetry.breadcrumbs.any { (message, _) -> message == "review_outcome" })
    }

    @Test
    fun `contextual review waits while shouldRequest is false and triggers when it becomes true while resumed`() {
        val fakeRepo = FakeReviewRepository(sessionCount = 3, hasPrompted = false, available = true, launchResult = true)
        val useCase = RequestInAppReviewUseCase(reviewRepository = fakeRepo)
        var reviewReady by mutableStateOf(value = false)

        compose.setContent {
            CompositionLocalProvider(
                LocalRequestInAppReview provides useCase,
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect(shouldRequest = reviewReady)
            }
        }
        compose.waitForIdle()
        assertEquals(0, fakeRepo.launchCalls)
        assertEquals(0, fakeRepo.incrementCalls)

        // Turning ready while Activity is already resumed immediately triggers the review request.
        reviewReady = true
        compose.waitForIdle()
        assertEquals(1, fakeRepo.launchCalls)
        assertEquals(1, fakeRepo.incrementCalls)

        // Toggling false -> true again in the same session must not repeat the request.
        reviewReady = false
        compose.waitForIdle()
        reviewReady = true
        compose.waitForIdle()
        assertEquals(1, fakeRepo.launchCalls)
        assertEquals(1, fakeRepo.incrementCalls)
    }

    @Test
    fun `ineligible automatic review still records session once and does not log ga4 event`() {
        val fakeRepo = FakeReviewRepository(sessionCount = 1, hasPrompted = false)
        val useCase = RequestInAppReviewUseCase(reviewRepository = fakeRepo)

        compose.setContent {
            CompositionLocalProvider(
                LocalRequestInAppReview provides useCase,
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect()
            }
        }
        compose.waitForIdle()

        assertEquals(0, fakeRepo.launchCalls)
        assertEquals(1, fakeRepo.incrementCalls)
        assertTrue(telemetry.loggedEvents.none { it.name == InAppReviewAnalytics.EVENT })
        assertTrue(telemetry.breadcrumbs.any { (message, _) -> message == "review_outcome" })
    }

    @Test
    fun `configuration change retains session guard without repeating review request`() {
        val sharedStore = ViewModelStore()
        val sharedOwner = object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore = sharedStore
        }
        val fakeRepo = FakeReviewRepository(sessionCount = 3, hasPrompted = false, available = true, launchResult = true)
        val useCase = RequestInAppReviewUseCase(reviewRepository = fakeRepo)

        val first = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        first.get().setContent {
            CompositionLocalProvider(
                LocalViewModelStoreOwner provides sharedOwner,
                LocalRequestInAppReview provides useCase,
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect()
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertEquals(1, fakeRepo.incrementCalls)

        first.pause().stop().destroy()
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()

        val second = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        second.get().setContent {
            CompositionLocalProvider(
                LocalViewModelStoreOwner provides sharedOwner,
                LocalRequestInAppReview provides useCase,
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect()
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()

        assertEquals(1, fakeRepo.incrementCalls)
        second.pause().stop().destroy()
        sharedStore.clear()
    }

    @Test
    fun `stopping activity cancels pre-launch request cleanly and allows retry on next resume`() {
        val availabilityGate = CompletableDeferred<Boolean>()
        var availabilityCalls = 0
        var cancelled = false
        val fakeRepo = object : FakeReviewRepository(sessionCount = 3, hasPrompted = false, available = true, launchResult = true) {
            override suspend fun isReviewAvailable(activity: Activity): Boolean {
                availabilityCalls++
                return if (availabilityCalls == 1) {
                    try {
                        availabilityGate.await()
                    } catch (e: CancellationException) {
                        cancelled = true
                        throw e
                    }
                } else {
                    true
                }
            }
        }
        val useCase = RequestInAppReviewUseCase(reviewRepository = fakeRepo)

        compose.setContent {
            CompositionLocalProvider(
                LocalRequestInAppReview provides useCase,
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect()
            }
        }
        compose.waitForIdle()
        assertEquals(1, availabilityCalls)

        // Stopping cancels pre-launch work without incrementing session count or reporting failure.
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.waitForIdle()
        assertTrue(cancelled)
        assertEquals(0, fakeRepo.incrementCalls)
        assertTrue(telemetry.nonFatals.isEmpty())

        // Returning to RESUMED retries cleanly and completes once.
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(2, availabilityCalls)
        assertEquals(1, fakeRepo.launchCalls)
        assertEquals(1, fakeRepo.incrementCalls)
    }

    @Test
    fun `pausing while play review overlay is active does not cancel in-flight launch`() {
        val launchGate = CompletableDeferred<Boolean>()
        val fakeRepo = object : FakeReviewRepository(sessionCount = 3, hasPrompted = false, available = true, launchResult = true) {
            override suspend fun launchReview(activity: Activity): Boolean {
                launchCalls++
                return launchGate.await()
            }
        }
        val useCase = RequestInAppReviewUseCase(reviewRepository = fakeRepo)

        compose.setContent {
            CompositionLocalProvider(
                LocalRequestInAppReview provides useCase,
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect()
            }
        }
        compose.waitForIdle()
        assertEquals(1, fakeRepo.launchCalls)

        // Play review overlay pauses the Activity (STARTED) without stopping it.
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.waitForIdle()

        // Review dialog completes while paused.
        launchGate.complete(true)
        compose.waitForIdle()

        assertTrue(fakeRepo.promptedValue)
        assertEquals(1, fakeRepo.incrementCalls)
        assertEquals(1, telemetry.loggedEvents.count { it.name == InAppReviewAnalytics.EVENT })
    }

    @Test
    fun `activity destruction during asynchronous review request cancels cleanly`() {
        var cancelled = false
        val started = CompletableDeferred<Unit>()
        val fakeRepo = object : FakeReviewRepository(sessionCount = 3, hasPrompted = false, available = true, launchResult = true) {
            override suspend fun isReviewAvailable(activity: Activity): Boolean {
                started.complete(Unit)
                return try {
                    CompletableDeferred<Boolean>().await()
                } catch (e: CancellationException) {
                    cancelled = true
                    throw e
                }
            }
        }
        val useCase = RequestInAppReviewUseCase(reviewRepository = fakeRepo)

        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        controller.get().setContent {
            CompositionLocalProvider(
                LocalRequestInAppReview provides useCase,
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect()
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertTrue(started.isCompleted)

        controller.pause().stop().destroy()
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()

        assertTrue(cancelled)
        assertEquals(0, fakeRepo.incrementCalls)
        assertTrue(telemetry.nonFatals.isEmpty())
    }

    @Test
    fun `review defers while in-app update flow is active and runs once update settles`() {
        val updateGate = CompletableDeferred<InAppUpdateResult>()
        val updateRepository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> = flow {
                emit(updateGate.await())
            }
        }
        val fakeReviewRepo = FakeReviewRepository(sessionCount = 3, hasPrompted = false, available = true, launchResult = true)
        val requestReview = RequestInAppReviewUseCase(reviewRepository = fakeReviewRepo)

        compose.setContent {
            CompositionLocalProvider(
                LocalInAppUpdateRepository provides updateRepository,
                LocalRequestInAppReview provides requestReview,
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
                InAppReviewEffect()
            }
        }
        compose.waitForIdle()

        // While update check is in flight, review must not launch.
        assertEquals(0, fakeReviewRepo.launchCalls)
        assertEquals(0, fakeReviewRepo.incrementCalls)

        // Settling update to NotAvailable unblocks review immediately.
        updateGate.complete(InAppUpdateResult.NotAvailable)
        compose.waitForIdle()

        assertEquals(1, fakeReviewRepo.launchCalls)
        assertEquals(1, fakeReviewRepo.incrementCalls)
    }

    @Test
    fun `review stays deferred while immediate update flow is started`() {
        val updateRepository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> =
                flowOf(InAppUpdateResult.Started)
        }
        val fakeReviewRepo = FakeReviewRepository(sessionCount = 3, hasPrompted = false, available = true, launchResult = true)
        val requestReview = RequestInAppReviewUseCase(reviewRepository = fakeReviewRepo)

        compose.setContent {
            CompositionLocalProvider(
                LocalInAppUpdateRepository provides updateRepository,
                LocalRequestInAppReview provides requestReview,
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
                InAppReviewEffect()
            }
        }
        compose.waitForIdle()

        assertEquals(0, fakeReviewRepo.launchCalls)
        assertEquals(0, fakeReviewRepo.incrementCalls)
    }

    @Test
    fun `review defers regardless of sibling order with InAppUpdateEffect`() {
        val updateGate = CompletableDeferred<InAppUpdateResult>()
        val updateRepository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> = flow {
                emit(updateGate.await())
            }
        }
        val fakeReviewRepo = FakeReviewRepository(sessionCount = 3, hasPrompted = false, available = true, launchResult = true)
        val requestReview = RequestInAppReviewUseCase(reviewRepository = fakeReviewRepo)

        compose.setContent {
            CompositionLocalProvider(
                LocalInAppUpdateRepository provides updateRepository,
                LocalRequestInAppReview provides requestReview,
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect()
                InAppUpdateEffect()
            }
        }
        compose.waitForIdle()

        assertEquals(0, fakeReviewRepo.launchCalls)

        updateGate.complete(InAppUpdateResult.NotAvailable)
        compose.waitForIdle()

        assertEquals(1, fakeReviewRepo.launchCalls)
        assertEquals(1, fakeReviewRepo.incrementCalls)
    }

    @Test
    fun `review error records non-fatal diagnostics and does not retry in same session`() {
        var calls = 0
        val failingRepo = object : FakeReviewRepository(sessionCount = 3, hasPrompted = false) {
            override fun sessionCount(): Flow<Int> {
                calls++
                return flow { throw IllegalStateException("storage failed") }
            }
        }
        val useCase = RequestInAppReviewUseCase(reviewRepository = failingRepo)

        compose.setContent {
            CompositionLocalProvider(
                LocalRequestInAppReview provides useCase,
                LocalTelemetry provides telemetry,
            ) {
                InAppReviewEffect()
            }
        }
        compose.waitForIdle()

        assertEquals(1, calls)
        assertEquals(1, telemetry.nonFatals.size)
        assertTrue(telemetry.breadcrumbs.any { (message, _) -> message == "review_request_failed" })

        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(1, calls)
    }

    private open class FakeReviewRepository(
        private val sessionCount: Int = 0,
        private val hasPrompted: Boolean = false,
        private val available: Boolean = true,
        private val launchResult: Boolean = true,
    ) : ReviewRepository {
        var launchCalls: Int = 0
        var incrementCalls: Int = 0
        var promptedValue: Boolean = hasPrompted

        override fun sessionCount(): Flow<Int> = flowOf(sessionCount)
        override fun hasPromptedReview(): Flow<Boolean> = flowOf(promptedValue)
        override suspend fun incrementSessionCount() {
            incrementCalls++
        }

        override suspend fun setHasPromptedReview(value: Boolean) {
            promptedValue = value
        }

        override suspend fun isReviewAvailable(activity: Activity): Boolean = available
        override suspend fun launchReview(activity: Activity): Boolean {
            launchCalls++
            return launchResult
        }
    }
}
