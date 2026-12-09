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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.effects

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.InAppUpdateRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.analytics.InAppUpdateAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.compositions.LocalInAppUpdateRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class InAppUpdateEffectTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val telemetry = FakeTelemetryRepository()

    @Test
    fun `missing repository binding is a safe no-op`() {
        compose.setContent {
            CompositionLocalProvider(
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
            }
        }
        compose.waitForIdle()

        assertTrue(telemetry.loggedEvents.isEmpty())
        assertTrue(telemetry.breadcrumbs.isEmpty())
    }

    @Test
    fun `settled update result stops repeating on later resumes and recompositions`() {
        var calls = 0
        val repository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> {
                calls++
                return flowOf(InAppUpdateResult.NotAvailable)
            }
        }
        var trigger by mutableIntStateOf(value = 0)

        compose.setContent {
            CompositionLocalProvider(
                LocalInAppUpdateRepository provides repository,
                LocalTelemetry provides telemetry,
            ) {
                trigger.let { InAppUpdateEffect() }
            }
        }
        compose.waitForIdle()
        assertEquals(1, calls)

        // Recomposition must not re-check.
        trigger++
        compose.waitForIdle()
        assertEquals(1, calls)

        // Pause and resume must skip once settled.
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()

        assertEquals(1, calls)
        assertTrue(telemetry.breadcrumbs.any { (message, _) -> message == "update_request_skipped" })
    }

    @Test
    fun `started immediate update stays unsettled and recovers on next resume`() {
        val responses = ArrayDeque(
            listOf(
                InAppUpdateResult.Started,
                InAppUpdateResult.Started,
                InAppUpdateResult.NotAvailable,
            ),
        )
        var calls = 0
        var activeObserved = false
        val repository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> {
                calls++
                return flowOf(responses.removeFirst())
            }
        }

        compose.setContent {
            CompositionLocalProvider(
                LocalInAppUpdateRepository provides repository,
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
                activeObserved = rememberIsInAppUpdateActiveState().value
            }
        }
        compose.waitForIdle()
        assertEquals(1, calls)
        assertTrue(activeObserved)

        // First interruption recovery resume.
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(2, calls)
        assertTrue(activeObserved)

        // Final resume settles to NotAvailable and clears active state.
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(3, calls)
        assertFalse(activeObserved)

        // Further resume does not re-check once settled.
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(3, calls)

        val updateOutcomes = telemetry.loggedEvents
            .filter { it.name == InAppUpdateAnalytics.EVENT }
            .map { (it.params.getValue(InAppUpdateAnalytics.Params.OUTCOME) as AnalyticsValue.Str).value }
        assertEquals(listOf("started", "started"), updateOutcomes)
    }

    @Test
    fun `host unavailable leaves session unsettled and retries on next resume`() {
        val responses = ArrayDeque(
            listOf(
                InAppUpdateResult.HostUnavailable,
                InAppUpdateResult.NotAllowed,
            ),
        )
        var calls = 0
        val repository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> {
                calls++
                return flowOf(responses.removeFirst())
            }
        }

        compose.setContent {
            CompositionLocalProvider(
                LocalInAppUpdateRepository provides repository,
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
            }
        }
        compose.waitForIdle()
        assertEquals(1, calls)

        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(2, calls)

        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(2, calls)

        val outcomes = telemetry.loggedEvents
            .filter { it.name == InAppUpdateAnalytics.EVENT }
            .map { (it.params.getValue(InAppUpdateAnalytics.Params.OUTCOME) as AnalyticsValue.Str).value }
        assertEquals(listOf("not_allowed"), outcomes)
    }

    @Test
    fun `backgrounding cancels in-flight update query and allows retry on next resume`() {
        var calls = 0
        var cancelledCount = 0
        val gate = CompletableDeferred<InAppUpdateResult>()
        val repository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> = flow {
                calls++
                if (calls == 1) {
                    try {
                        emit(gate.await())
                    } catch (e: CancellationException) {
                        cancelledCount++
                        throw e
                    }
                } else {
                    emit(InAppUpdateResult.NotAvailable)
                }
            }
        }

        compose.setContent {
            CompositionLocalProvider(
                LocalInAppUpdateRepository provides repository,
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
            }
        }
        compose.waitForIdle()
        assertEquals(1, calls)

        // Pausing cancels the obsolete in-flight query without reporting a non-fatal failure.
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.waitForIdle()
        assertEquals(1, cancelledCount)
        assertTrue(telemetry.nonFatals.isEmpty())

        // Resuming retries cleanly and settles.
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(2, calls)
    }

    @Test
    fun `exception settles session and reports non-fatal diagnostics`() {
        var calls = 0
        val repository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> = flow {
                calls++
                throw IllegalStateException("play failure")
            }
        }

        compose.setContent {
            CompositionLocalProvider(
                LocalInAppUpdateRepository provides repository,
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
            }
        }
        compose.waitForIdle()
        assertEquals(1, calls)
        assertEquals(1, telemetry.nonFatals.size)
        assertTrue(telemetry.breadcrumbs.any { (message, _) -> message == "update_request_failed" })

        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertEquals(1, calls)
    }

    @Test
    fun `configuration change retains settled session without retaining old activity`() {
        val sharedStore = ViewModelStore()
        val sharedOwner = object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore = sharedStore
        }
        var calls = 0
        val seenActivities = mutableListOf<ComponentActivity>()
        val repository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> {
                calls++
                seenActivities.add(host.activity as ComponentActivity)
                return flowOf(InAppUpdateResult.NotAvailable)
            }
        }

        val firstController = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        firstController.get().setContent {
            CompositionLocalProvider(
                LocalViewModelStoreOwner provides sharedOwner,
                LocalInAppUpdateRepository provides repository,
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertEquals(1, calls)

        firstController.pause().stop().destroy()
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()

        // New Activity sharing the same ViewModelStoreOwner simulates configuration change.
        val secondController = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        secondController.get().setContent {
            CompositionLocalProvider(
                LocalViewModelStoreOwner provides sharedOwner,
                LocalInAppUpdateRepository provides repository,
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()

        assertEquals(1, calls)
        assertEquals(listOf(firstController.get()), seenActivities)
        secondController.pause().stop().destroy()
        sharedStore.clear()
    }

    @Test
    fun `activity destruction during asynchronous request cancels cleanly`() {
        var cancelled = false
        val started = CompletableDeferred<Unit>()
        val repository = object : InAppUpdateRepository {
            override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> = flow {
                started.complete(Unit)
                try {
                    CompletableDeferred<Unit>().await()
                } catch (e: CancellationException) {
                    cancelled = true
                    throw e
                }
            }
        }

        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        controller.get().setContent {
            CompositionLocalProvider(
                LocalInAppUpdateRepository provides repository,
                LocalTelemetry provides telemetry,
            ) {
                InAppUpdateEffect()
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertTrue(started.isCompleted)

        controller.pause().stop().destroy()
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()

        assertTrue(cancelled)
        assertTrue(telemetry.nonFatals.isEmpty())
    }
}
