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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.controllers

import android.app.Activity
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAd
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.remote.AdsSdkInitializer
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.repositories.AdsSettingsRepository
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.time.TimeSource

@OptIn(ExperimentalCoroutinesApi::class)
class AppOpenAdControllerTest {
    private val testScope = CoroutineScope(Dispatchers.Unconfined)
    private val controllers = mutableListOf<AppOpenAdController>()

    /**
     * Eager dispatchers for tests using `runBlocking`. A queued `StandardTestDispatcher` cannot
     * progress there without scheduler advancement, leaving dispatcher switches suspended.
     */
    private fun eagerDispatchers(): TestDispatchers =
        TestDispatchers(UnconfinedTestDispatcher())

    private class FakeAdsSdkInitializer(
        private val succeed: Boolean = true,
    ) : AdsSdkInitializer {
        private val ready = MutableStateFlow(value = false)
        override val isReady: StateFlow<Boolean> = ready.asStateFlow()

        var initializations: Int = 0
            private set

        override suspend fun ensureInitialized(disableNativeValidator: Boolean): Boolean {
            initializations++
            if (succeed) ready.value = true
            return succeed
        }
    }

    private lateinit var initializer: FakeAdsSdkInitializer
    private lateinit var diagnostics: FakeTelemetryRepository

    /**
     * android.util.Log is a stub that throws in plain JVM unit tests, and AppOpenAdController logs
     * warnings on SDK or preference failures.
     */
    @BeforeEach
    fun resetFixtures() {
        initializer = FakeAdsSdkInitializer()
        diagnostics = FakeTelemetryRepository()
        mockkStatic(Log::class)
        every { Log.e(any(), any()) } returns 0
        every { Log.w(any(), any<String>()) } returns 0
        every { Log.w(any(), any<String>(), any()) } returns 0
        every { Log.d(any(), any()) } returns 0
    }

    @AfterEach
    fun tearDown() {
        controllers.forEach(AppOpenAdController::close)
        controllers.clear()
        unmockkObject(AppOpenAd.Companion)
        unmockkStatic(Log::class)
    }

    private fun availableActivity(
        finishing: Boolean = false,
        destroyed: Boolean = false,
        changingConfigurations: Boolean = false,
    ): Activity = mockk(relaxed = true) {
        every { isFinishing } returns finishing
        every { isDestroyed } returns destroyed
        every { isChangingConfigurations } returns changingConfigurations
    }

    private fun lifecycleActivity(
        state: () -> Lifecycle.State,
        finishing: () -> Boolean = { false },
        destroyed: () -> Boolean = { false },
        changingConfigurations: () -> Boolean = { false },
    ): ComponentActivity {
        val lifecycle = mockk<Lifecycle> {
            every { currentState } answers { state() }
        }
        return mockk(relaxed = true) {
            every { this@mockk.lifecycle } returns lifecycle
            every { isFinishing } answers { finishing() }
            every { isDestroyed } answers { destroyed() }
            every { isChangingConfigurations } answers { changingConfigurations() }
        }
    }

    private fun managerWith(
        adsSdkInitializer: AdsSdkInitializer = initializer,
        dataStore: AdsSettingsRepository = stubDataStore(adsEnabled = false),
    ): AppOpenAdController = AppOpenAdController(
        dispatchers = eagerDispatchers(),
        adsSdkInitializer = adsSdkInitializer,
        adsSettingsRepository = dataStore,
        diagnostics = diagnostics,
    ).also(controllers::add)

    private fun stubDataStore(
        adsEnabled: Boolean,
        reduceAds: Boolean = false,
    ): AdsSettingsRepository = mockk {
        every { this@mockk.adsEnabled } returns MutableStateFlow(adsEnabled)
        every { observeReduceAds() } returns flowOf(reduceAds)
    }

    private fun installLoadedAd(controller: AppOpenAdController, ad: AppOpenAd): Any {
        val mgrField = AppOpenAdController::class.java.getDeclaredField("appOpenAdManager")
        mgrField.isAccessible = true
        val inner = mgrField.get(controller)!!
        val adField = inner.javaClass.getDeclaredField("appOpenAd")
        adField.isAccessible = true
        adField.set(inner, ad)
        val loadMarkField = inner.javaClass.getDeclaredField("loadMark")
        loadMarkField.isAccessible = true
        loadMarkField.set(inner, TimeSource.Monotonic.markNow())
        return inner
    }

    @Test
    fun `initializeAds delegates SDK initialization`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))

        runBlocking { manager.initializeAds("id") }

        assertEquals(1, initializer.initializations)
    }

    @Test
    fun `initializeAds skips registering manager when SDK initialization returns false`() {
        val failingInitializer = FakeAdsSdkInitializer(succeed = false)
        val manager = managerWith(
            adsSdkInitializer = failingInitializer,
            dataStore = stubDataStore(adsEnabled = true),
        )

        runBlocking { manager.initializeAds("id") }

        assertEquals(1, failingInitializer.initializations)
        val mgrField = AppOpenAdController::class.java.getDeclaredField("appOpenAdManager")
        mgrField.isAccessible = true
        assertNull(mgrField.get(manager))
    }

    @Test
    fun `showAdIfAvailable before init notifies completion listener`() {
        val manager = managerWith()
        var completed = false

        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = testScope,
            onShowAdCompleteListener = { completed = true },
        )

        assertTrue(completed)
    }

    @Test
    fun `loadAd does not load when already loading or available`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        val mgrField = AppOpenAdController::class.java.getDeclaredField("appOpenAdManager")
        mgrField.isAccessible = true
        val inner = mgrField.get(manager)!!

        val loadingField = inner.javaClass.getDeclaredField("isLoadingAd")
        loadingField.isAccessible = true
        loadingField.setBoolean(inner, true)

        mockkObject(AppOpenAd.Companion)
        inner.javaClass.getDeclaredMethod("loadAd").apply {
            isAccessible = true
            invoke(inner)
        }
        verify(exactly = 0) { AppOpenAd.load(any(), any()) }

        loadingField.setBoolean(inner, false)
        val adField = inner.javaClass.getDeclaredField("appOpenAd")
        adField.isAccessible = true
        adField.set(inner, mockk<AppOpenAd>())
        val markField = inner.javaClass.getDeclaredField("loadMark")
        markField.isAccessible = true
        markField.set(inner, TimeSource.Monotonic.markNow())

        inner.javaClass.getDeclaredMethod("loadAd").apply {
            isAccessible = true
            invoke(inner)
        }
        verify(exactly = 0) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `showAdIfAvailable loads when no ad`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        var completed = false
        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = testScope,
            onShowAdCompleteListener = { completed = true },
        )

        assertTrue(completed)
        verify { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `callback dismiss reloads ad and notifies completion listener once`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        val ad = mockk<AppOpenAd>(relaxed = true)
        val inner = installLoadedAd(manager, ad)

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        val slot = slot<AppOpenAdEventCallback>()
        every { ad.adEventCallback = capture(slot) } returns Unit

        var completions = 0
        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = testScope,
            onShowAdCompleteListener = { completions++ },
        )

        slot.captured.onAdDismissedFullScreenContent()
        slot.captured.onAdDismissedFullScreenContent()

        val showField = inner.javaClass.getDeclaredField("isShowingAd")
        showField.isAccessible = true
        assertFalse(showField.getBoolean(inner))
        assertEquals(1, completions)
        verify { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `callback failed to show resets state, notifies completion listener, and reloads`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        val ad = mockk<AppOpenAd>(relaxed = true)
        val inner = installLoadedAd(manager, ad)

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        val slot = slot<AppOpenAdEventCallback>()
        every { ad.adEventCallback = capture(slot) } returns Unit

        var completions = 0
        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = testScope,
            onShowAdCompleteListener = { completions++ },
        )

        slot.captured.onAdFailedToShowFullScreenContent(mockk(relaxed = true))

        val showField = inner.javaClass.getDeclaredField("isShowingAd")
        showField.isAccessible = true
        assertFalse(showField.getBoolean(inner))
        assertEquals(1, completions)
        verify(exactly = 1) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `unavailable activity before display skips show, keeps ad, and notifies listener`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        val ad = mockk<AppOpenAd>(relaxed = true)
        val inner = installLoadedAd(manager, ad)

        val unavailableActivities = listOf(
            availableActivity(finishing = true),
            availableActivity(destroyed = true),
            availableActivity(changingConfigurations = true),
            lifecycleActivity(state = { Lifecycle.State.STARTED }),
            lifecycleActivity(state = { Lifecycle.State.CREATED }),
        )

        unavailableActivities.forEach { activity ->
            var completions = 0
            manager.showAdIfAvailable(
                activity = activity,
                scope = testScope,
                onShowAdCompleteListener = { completions++ },
            )
            assertEquals(1, completions)
        }

        verify(exactly = 0) { ad.show(any()) }
        val adField = inner.javaClass.getDeclaredField("appOpenAd").apply { isAccessible = true }
        assertSame(ad, adField.get(inner))
    }

    /**
     * Activity leaves RESUMED while preference read is suspended.
     *
     * A later resumed activity can still show the preserved ad.
     */
    @Test
    fun `activity becoming unavailable during reduce-ads read skips show and preserves ad`() = runTest {
        val reduceAdsGate = CompletableDeferred<Boolean>()
        val dataStore = mockk<AdsSettingsRepository> {
            every { adsEnabled } returns MutableStateFlow(true)
            every { observeReduceAds() } returns flow { emit(reduceAdsGate.await()) }
        }
        val manager = managerWith(dataStore = dataStore)
        manager.initializeAds("unit")

        val ad = mockk<AppOpenAd>(relaxed = true)
        val inner = installLoadedAd(manager, ad)

        var currentState = Lifecycle.State.RESUMED
        val activity = lifecycleActivity(state = { currentState })

        var firstCompletions = 0
        manager.showAdIfAvailable(
            activity = activity,
            scope = backgroundScope,
            onShowAdCompleteListener = { firstCompletions++ },
        )

        assertEquals(0, firstCompletions)

        currentState = Lifecycle.State.STARTED
        reduceAdsGate.complete(false)

        assertEquals(1, firstCompletions)
        verify(exactly = 0) { ad.show(any()) }
        val adField = inner.javaClass.getDeclaredField("appOpenAd").apply { isAccessible = true }
        assertSame(ad, adField.get(inner))

        val resumedActivity = lifecycleActivity(state = { Lifecycle.State.RESUMED })
        manager.showAdIfAvailable(
            activity = resumedActivity,
            scope = backgroundScope,
            onShowAdCompleteListener = {},
        )
        verify(exactly = 1) { ad.show(resumedActivity) }
    }

    @Test
    fun `concurrent show request during in-flight preference read completes immediately without double show`() = runTest {
        val reduceAdsGate = CompletableDeferred<Boolean>()
        val dataStore = mockk<AdsSettingsRepository> {
            every { adsEnabled } returns MutableStateFlow(true)
            every { observeReduceAds() } returns flow { emit(reduceAdsGate.await()) }
        }
        val manager = managerWith(dataStore = dataStore)
        manager.initializeAds("unit")

        val ad = mockk<AppOpenAd>(relaxed = true)
        val callbackSlot = slot<AppOpenAdEventCallback>()
        every { ad.adEventCallback = capture(callbackSlot) } returns Unit
        installLoadedAd(manager, ad)

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        val firstActivity = availableActivity()
        val secondActivity = availableActivity()
        var firstCompletions = 0
        var secondCompletions = 0

        manager.showAdIfAvailable(
            activity = firstActivity,
            scope = backgroundScope,
            onShowAdCompleteListener = { firstCompletions++ },
        )
        manager.showAdIfAvailable(
            activity = secondActivity,
            scope = backgroundScope,
            onShowAdCompleteListener = { secondCompletions++ },
        )

        assertEquals(0, firstCompletions)
        assertEquals(1, secondCompletions)

        reduceAdsGate.complete(false)

        verify(exactly = 1) { ad.show(firstActivity) }
        verify(exactly = 0) { ad.show(secondActivity) }
        assertEquals(0, firstCompletions)

        callbackSlot.captured.onAdDismissedFullScreenContent()
        assertEquals(1, firstCompletions)
    }

    @Test
    fun `cancelling a suspended show request clears in-flight state for subsequent requests`() = runTest {
        val firstGate = CompletableDeferred<Boolean>()
        var reads = 0
        val dataStore = mockk<AdsSettingsRepository> {
            every { adsEnabled } returns MutableStateFlow(true)
            every { observeReduceAds() } answers {
                reads++
                if (reads == 1) flow { emit(firstGate.await()) } else flowOf(false)
            }
        }
        val manager = managerWith(dataStore = dataStore)
        manager.initializeAds("unit")

        val ad = mockk<AppOpenAd>(relaxed = true)
        installLoadedAd(manager, ad)

        val cancelledScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = cancelledScope,
            onShowAdCompleteListener = {},
        )

        cancelledScope.cancel()

        val nextActivity = availableActivity()
        manager.showAdIfAvailable(
            activity = nextActivity,
            scope = backgroundScope,
            onShowAdCompleteListener = {},
        )

        verify(exactly = 1) { ad.show(nextActivity) }
    }

    @Test
    fun `ads disabled skips load and notifies completion listener`() {
        val adsEnabled = MutableStateFlow(true)
        val dataStore = mockk<AdsSettingsRepository> {
            every { this@mockk.adsEnabled } returns adsEnabled
            every { observeReduceAds() } returns flowOf(false)
        }
        val manager = managerWith(dataStore = dataStore)
        runBlocking { manager.initializeAds("unit") }
        adsEnabled.value = false

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        var completed = false
        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = testScope,
            onShowAdCompleteListener = { completed = true },
        )

        assertTrue(completed)
        verify(exactly = 0) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `reduce ads skips load and notifies completion listener`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true, reduceAds = true))
        runBlocking { manager.initializeAds("unit") }

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        var completed = false
        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = testScope,
            onShowAdCompleteListener = { completed = true },
        )

        assertTrue(completed)
        verify(exactly = 0) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `reduce ads read failure fails closed and notifies completion listener`() {
        val dataStore = mockk<AdsSettingsRepository> {
            every { adsEnabled } returns MutableStateFlow(true)
            every { observeReduceAds() } returns flow {
                throw StorageException(StorageException.Reason.FAILED)
            }
        }
        val manager = managerWith(dataStore = dataStore)
        runBlocking { manager.initializeAds("unit") }

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        var completed = false
        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = testScope,
            onShowAdCompleteListener = { completed = true },
        )

        assertTrue(completed)
        assertEquals(1, diagnostics.nonFatals.size)
        verify(exactly = 0) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `show throwing fails closed, resets showing flag, notifies listener, and reloads`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        val ad = mockk<AppOpenAd>(relaxed = true)
        every { ad.show(any()) } throws IllegalStateException("window gone")
        val inner = installLoadedAd(manager, ad)

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        var completions = 0
        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = testScope,
            onShowAdCompleteListener = { completions++ },
        )

        val showField = inner.javaClass.getDeclaredField("isShowingAd")
        showField.isAccessible = true
        val adField = inner.javaClass.getDeclaredField("appOpenAd").apply { isAccessible = true }
        assertFalse(showField.getBoolean(inner))
        assertNull(adField.get(inner))
        assertEquals(1, completions)
        assertEquals(1, diagnostics.nonFatals.size)
        verify(exactly = 1) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `load failure resets loading flag`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        val mgrField = AppOpenAdController::class.java.getDeclaredField("appOpenAdManager")
        mgrField.isAccessible = true
        val inner = mgrField.get(manager)!!

        mockkObject(AppOpenAd.Companion)
        val slot = slot<AdLoadCallback<AppOpenAd>>()
        every {
            AppOpenAd.load(any(), capture(slot))
        } answers {
            slot.captured.onAdFailedToLoad(mockk())
        }

        inner.javaClass.getDeclaredMethod("loadAd").apply {
            isAccessible = true
            invoke(inner)
        }

        val loadingField = inner.javaClass.getDeclaredField("isLoadingAd")
        loadingField.isAccessible = true
        assertFalse(loadingField.getBoolean(inner))
    }

    @Test
    fun `showAdIfAvailable completes listener without loading or showing when already showing`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        val mgrField = AppOpenAdController::class.java.getDeclaredField("appOpenAdManager")
        mgrField.isAccessible = true
        val inner = mgrField.get(manager)!!
        val showingField = inner.javaClass.getDeclaredField("isShowingAd")
        showingField.isAccessible = true
        showingField.setBoolean(inner, true)

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        var completions = 0
        manager.showAdIfAvailable(
            activity = availableActivity(),
            scope = testScope,
            onShowAdCompleteListener = { completions++ },
        )

        assertEquals(1, completions)
        verify(exactly = 0) { AppOpenAd.load(any(), any()) }
    }

    /**
     * The second request is suppressed while the first is still in flight.
     *
     * Once the in-flight request settles without producing an ad, a new one is allowed through.
     *
     * A held, unexpired ad must suppress additional load requests.
     */
    @Test
    fun `concurrent load requests chain correctly`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        val mgrField = AppOpenAdController::class.java.getDeclaredField("appOpenAdManager")
        mgrField.isAccessible = true
        val inner = mgrField.get(manager)!!

        mockkObject(AppOpenAd.Companion)
        val slot = slot<AdLoadCallback<AppOpenAd>>()
        every { AppOpenAd.load(any(), capture(slot)) } answers {}

        inner.javaClass.getDeclaredMethod("loadAd").apply {
            isAccessible = true
            invoke(inner)
        }
        inner.javaClass.getDeclaredMethod("loadAd").apply {
            isAccessible = true
            invoke(inner)
        }

        verify(exactly = 1) { AppOpenAd.load(any(), any()) }

        slot.captured.onAdFailedToLoad(mockk())
        inner.javaClass.getDeclaredMethod("loadAd").apply {
            isAccessible = true
            invoke(inner)
        }
        verify(exactly = 2) { AppOpenAd.load(any(), any()) }

        slot.captured.onAdLoaded(mockk())
        inner.javaClass.getDeclaredMethod("loadAd").apply {
            isAccessible = true
            invoke(inner)
        }
        verify(exactly = 2) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `loadAd fails closed and resets loading flag when AppOpenAd throws`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        val mgrField = AppOpenAdController::class.java.getDeclaredField("appOpenAdManager")
        mgrField.isAccessible = true
        val inner = mgrField.get(manager)!!

        mockkObject(AppOpenAd.Companion)
        every { AppOpenAd.load(any(), any()) } throws RuntimeException("fail")

        val method = inner.javaClass.getDeclaredMethod("loadAd")
        method.isAccessible = true
        method.invoke(inner)

        val loadingField = inner.javaClass.getDeclaredField("isLoadingAd")
        loadingField.isAccessible = true
        assertFalse(loadingField.getBoolean(inner))
        assertEquals(1, diagnostics.nonFatals.size)
    }

    @Test
    fun `no app open ad is loaded while ads are disabled`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = false))
        runBlocking { manager.initializeAds("unit") }

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        manager.showAdIfAvailable(availableActivity(), testScope)

        verify(exactly = 0) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `an app open ad is loaded while ads are enabled`() {
        val manager = managerWith(dataStore = stubDataStore(adsEnabled = true))
        runBlocking { manager.initializeAds("unit") }

        mockkObject(AppOpenAd.Companion)
        justRun { AppOpenAd.load(any(), any()) }

        manager.showAdIfAvailable(availableActivity(), testScope)

        verify { AppOpenAd.load(any(), any()) }
    }
}
