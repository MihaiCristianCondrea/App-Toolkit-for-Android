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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui

import android.app.Activity
import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.effects.ReviewReadinessEffect
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.OpenToolSheets
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolUsageTracker
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolReviewReadiness
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.data.repositories.NoOpTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.repositories.ReviewRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.compositions.LocalRequestInAppReview
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.effects.InAppReviewEffect
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.After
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
@Config(sdk = [36], application = Application::class)
class MainActivityReviewSessionTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** Ensure no open sheet remains registered across tests if an assertion failed mid-test. */
    @After
    fun tearDown() {
        OpenToolSheets.closed(ToolkitTileIds.UNIT_CONVERTER)
    }

    /**
     * Ending the first activity's session clears what was used in it, although the readiness lives
     * with the process.
     *
     * A new app session does not ask for a review until something is used in it.
     */
    @Test
    fun `new application session requires fresh meaningful usage even when sharing readiness instance`() {
        val processReadiness = ToolReviewReadiness()
        val reviewRepo = CountingReviewRepository()
        val requestReview = RequestInAppReviewUseCase(reviewRepository = reviewRepo)

        val firstController = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        firstController.get().setContent {
            SessionHostContent(
                viewModelStoreOwner = firstController.get(),
                readiness = processReadiness,
                requestReview = requestReview,
            )
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertEquals(0, reviewRepo.incrementCalls)

        ToolUsageTracker(
            telemetryRepository = NoOpTelemetryRepository,
            toolId = ToolkitTileIds.DICE_ROLL,
            reviewReadiness = processReadiness,
        ).markUsed()
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertTrue(processReadiness.isReady.value)
        assertEquals(1, reviewRepo.incrementCalls)

        firstController.pause().stop().destroy()
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertFalse(processReadiness.isReady.value)

        val secondController = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        secondController.get().setContent {
            SessionHostContent(
                viewModelStoreOwner = secondController.get(),
                readiness = processReadiness,
                requestReview = requestReview,
            )
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertEquals(1, reviewRepo.incrementCalls)

        ToolUsageTracker(
            telemetryRepository = NoOpTelemetryRepository,
            toolId = ToolkitTileIds.COIN_FLIP,
            reviewReadiness = processReadiness,
        ).markUsed()
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertEquals(2, reviewRepo.incrementCalls)

        secondController.pause().stop().destroy()
    }

    /**
     * The first activity is destroyed while the shared ViewModelStore stays, as in a configuration
     * change.
     */
    @Test
    fun `configuration change retains meaningful usage and does not repeat review request`() {
        val processReadiness = ToolReviewReadiness()
        val reviewRepo = CountingReviewRepository()
        val requestReview = RequestInAppReviewUseCase(reviewRepository = reviewRepo)
        val sharedStore = ViewModelStore()
        val sharedOwner = object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore = sharedStore
        }

        val firstController = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        firstController.get().setContent {
            SessionHostContent(
                viewModelStoreOwner = sharedOwner,
                readiness = processReadiness,
                requestReview = requestReview,
            )
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()

        ToolUsageTracker(
            telemetryRepository = NoOpTelemetryRepository,
            toolId = ToolkitTileIds.DICE_ROLL,
            reviewReadiness = processReadiness,
        ).markUsed()
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertTrue(processReadiness.isReady.value)
        assertEquals(1, reviewRepo.incrementCalls)

        firstController.pause().stop().destroy()
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()

        val secondController = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        secondController.get().setContent {
            SessionHostContent(
                viewModelStoreOwner = sharedOwner,
                readiness = processReadiness,
                requestReview = requestReview,
            )
        }
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()

        assertTrue(processReadiness.isReady.value)
        assertEquals(1, reviewRepo.incrementCalls)

        secondController.pause().stop().destroy()
        sharedStore.clear()
    }

    /** Backgrounding and returning preserves meaningful usage while keeping review deferred until close. */
    @Test
    fun `backgrounding and returning preserve readiness and open sheets defer review until closed`() {
        val processReadiness = ToolReviewReadiness()
        val reviewRepo = CountingReviewRepository()
        val requestReview = RequestInAppReviewUseCase(reviewRepository = reviewRepo)

        compose.setContent {
            SessionHostContent(
                viewModelStoreOwner = compose.activity,
                readiness = processReadiness,
                requestReview = requestReview,
            )
        }
        compose.waitForIdle()

        OpenToolSheets.opened(ToolkitTileIds.UNIT_CONVERTER)
        ToolUsageTracker(
            telemetryRepository = NoOpTelemetryRepository,
            toolId = ToolkitTileIds.UNIT_CONVERTER,
            reviewReadiness = processReadiness,
        ).markUsed()
        compose.waitForIdle()
        assertEquals(0, reviewRepo.incrementCalls)

        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitForIdle()
        assertTrue(processReadiness.isReady.value)
        assertEquals(0, reviewRepo.incrementCalls)

        OpenToolSheets.closed(ToolkitTileIds.UNIT_CONVERTER)
        compose.waitForIdle()
        assertEquals(1, reviewRepo.incrementCalls)
    }

    @Composable
    private fun SessionHostContent(
        viewModelStoreOwner: ViewModelStoreOwner,
        readiness: ToolReviewReadiness,
        requestReview: RequestInAppReviewUseCase,
    ) {
        CompositionLocalProvider(
            LocalViewModelStoreOwner provides viewModelStoreOwner,
            LocalRequestInAppReview provides requestReview,
            LocalTelemetry provides NoOpTelemetryRepository,
        ) {
            ReviewReadinessEffect(reviewReadiness = readiness)
            val toolsReady by readiness.isReady.collectAsStateWithLifecycle()
            val hasOpenSheets by OpenToolSheets.hasOpenSheets.collectAsStateWithLifecycle()
            InAppReviewEffect(shouldRequest = toolsReady && !hasOpenSheets)
        }
    }

    private class CountingReviewRepository : ReviewRepository {
        var incrementCalls: Int = 0
            private set

        override fun sessionCount(): Flow<Int> = flowOf(0)

        override suspend fun incrementSessionCount() {
            incrementCalls++
        }

        override fun hasPromptedReview(): Flow<Boolean> = flowOf(false)

        override suspend fun setHasPromptedReview(value: Boolean) = Unit

        override suspend fun isReviewAvailable(activity: Activity): Boolean = false

        override suspend fun launchReview(activity: Activity): Boolean = false

        override suspend fun <T> withRequestLock(block: suspend () -> T): T = block()
    }
}
