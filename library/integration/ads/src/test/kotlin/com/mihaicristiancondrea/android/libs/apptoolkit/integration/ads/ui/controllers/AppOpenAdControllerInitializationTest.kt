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
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAd
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.remote.AdsSdkInitializer
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.repositories.AdsSettingsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Verifies that controller initialization delegates SDK startup to [AdsSdkInitializer] and uses
 * the same ads-enabled preference as the ad views, including runtime enablement changes.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppOpenAdControllerInitializationTest {

    private val controllers = mutableListOf<AppOpenAdController>()

    private class FakeAdsSdkInitializer(
        private val succeed: Boolean = true,
    ) : AdsSdkInitializer {
        private val ready = MutableStateFlow(value = false)
        override val isReady: StateFlow<Boolean> = ready.asStateFlow()

        var calls: Int = 0
            private set

        var lastDisableNativeValidator: Boolean? = null
            private set

        override suspend fun ensureInitialized(disableNativeValidator: Boolean): Boolean {
            calls++
            lastDisableNativeValidator = disableNativeValidator
            if (succeed) ready.value = true
            return succeed
        }
    }

    private lateinit var initializer: FakeAdsSdkInitializer

    @BeforeEach
    fun setUp() {
        initializer = FakeAdsSdkInitializer()
    }

    @AfterEach
    fun tearDown() {
        controllers.forEach(AppOpenAdController::close)
        controllers.clear()
        unmockkObject(AppOpenAd.Companion)
    }

    /**
     * `observeAdsEnabled()` returns a Flow; inside mockk `verify` the call is recorded rather than
     * collected, so UnusedFlow does not apply.
     */
    @Suppress("UnusedFlow")
    @Test
    fun `ads enablement is read from the same flow the ad views observe`() = runTest {
        val dataStore = mockk<AdsSettingsRepository>()
        every { dataStore.adsEnabled } returns MutableStateFlow(true)
        every { dataStore.observeReduceAds() } returns flowOf(false)
        val controller = controllerWith(dataStore = dataStore)

        controller.initializeAds(appOpenUnitId = "unit")

        verify { dataStore.adsEnabled }
        verify(exactly = 0) { dataStore.observeAdsEnabled() }
    }

    @Test
    fun `initializeAds delegates SDK startup when ads are enabled`() = runTest {
        val dataStore = stubRepository(adsEnabled = true)
        val controller = controllerWith(dataStore = dataStore)

        controller.initializeAds(appOpenUnitId = "unit")

        assertEquals(1, initializer.calls)
        assertTrue(initializer.isReady.value)
    }

    /** The session's consent update found consent from an earlier session. */
    @Test
    fun `the SDK waits for UMP to allow ad requests, then starts once`() = runTest {
        val canRequestAds = MutableStateFlow(false)
        val controller = controllerWith(dataStore = stubRepository(adsEnabled = true), canRequestAds = canRequestAds)

        controller.initializeAds(appOpenUnitId = "unit")
        assertEquals(0, initializer.calls)
        assertEquals(false, initializer.isReady.value)

        canRequestAds.value = true
        assertEquals(1, initializer.calls)
        assertTrue(initializer.isReady.value)
    }

    @Test
    fun `UMP allowing ads starts nothing while ads are turned off`() = runTest {
        val canRequestAds = MutableStateFlow(false)
        val controller = controllerWith(dataStore = stubRepository(adsEnabled = false), canRequestAds = canRequestAds)

        controller.initializeAds(appOpenUnitId = "unit")
        canRequestAds.value = true

        assertEquals(0, initializer.calls)
    }

    @Test
    fun `ads turned on start only once UMP allows them`() = runTest {
        val adsEnabled = MutableStateFlow(false)
        val canRequestAds = MutableStateFlow(false)
        val dataStore = mockk<AdsSettingsRepository> {
            every { this@mockk.adsEnabled } returns adsEnabled
            every { observeReduceAds() } returns flowOf(false)
        }
        val controller = controllerWith(dataStore = dataStore, canRequestAds = canRequestAds)

        controller.initializeAds(appOpenUnitId = "unit")
        adsEnabled.value = true
        assertEquals(0, initializer.calls)

        canRequestAds.value = true
        assertEquals(1, initializer.calls)
    }

    @Test
    fun `enabling ads at runtime delegates SDK initialization`() = runTest {
        val adsEnabled = MutableStateFlow(false)
        val dataStore = mockk<AdsSettingsRepository> {
            every { this@mockk.adsEnabled } returns adsEnabled
            every { observeReduceAds() } returns flowOf(false)
        }
        val controller = controllerWith(dataStore = dataStore)

        controller.initializeAds(appOpenUnitId = "unit")
        assertEquals(0, initializer.calls)

        adsEnabled.value = true

        assertEquals(1, initializer.calls)
    }

    @Test
    fun `ensureAdsSdkInitialized delegates directly to AdsSdkInitializer`() = runTest {
        val controller = controllerWith(dataStore = stubRepository(adsEnabled = false))

        assertTrue(controller.ensureAdsSdkInitialized())
        assertEquals(1, initializer.calls)
        assertEquals(true, initializer.lastDisableNativeValidator)

        assertTrue(controller.ensureAdsSdkInitialized(disableNativeValidator = false))
        assertEquals(2, initializer.calls)
        assertEquals(false, initializer.lastDisableNativeValidator)
    }

    @Test
    fun `failed SDK initialization skips registering an app open loader`() = runTest {
        val failingInitializer = FakeAdsSdkInitializer(succeed = false)
        val controller = controllerWith(
            dataStore = stubRepository(adsEnabled = true),
            adsSdkInitializer = failingInitializer,
        )

        mockkObject(AppOpenAd.Companion)
        controller.initializeAds(appOpenUnitId = "unit")

        assertEquals(1, failingInitializer.calls)
        assertFalse(failingInitializer.isReady.value)
        var completed = false
        controller.showAdIfAvailable(
            activity = availableActivity(),
            scope = backgroundScope,
            onShowAdCompleteListener = { completed = true },
        )
        assertTrue(completed)
        verify(exactly = 0) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `a blank app open unit id initializes the SDK without registering an app open loader`() = runTest {
        val controller = controllerWith(dataStore = stubRepository(adsEnabled = true))

        mockkObject(AppOpenAd.Companion)
        controller.initializeAds(appOpenUnitId = "   ")

        assertEquals(1, initializer.calls)
        var completed = false
        controller.showAdIfAvailable(
            activity = availableActivity(),
            scope = backgroundScope,
            onShowAdCompleteListener = { completed = true },
        )
        assertTrue(completed)
        verify(exactly = 0) { AppOpenAd.load(any(), any()) }
    }

    @Test
    fun `the native ad validator is disabled by default`() = runTest {
        val controller = controllerWith(dataStore = stubRepository(adsEnabled = true))

        controller.initializeAds(appOpenUnitId = "unit")

        assertEquals(true, initializer.lastDisableNativeValidator)
    }

    @Test
    fun `hosts can opt in to the native ad validator`() = runTest {
        val controller = controllerWith(dataStore = stubRepository(adsEnabled = true))

        controller.initializeAds(appOpenUnitId = "unit", disableNativeValidator = false)

        assertEquals(false, initializer.lastDisableNativeValidator)
    }

    private fun stubRepository(adsEnabled: Boolean): AdsSettingsRepository = mockk {
        every { this@mockk.adsEnabled } returns MutableStateFlow(adsEnabled)
        every { observeReduceAds() } returns flowOf(false)
    }

    private fun availableActivity(): Activity = mockk(relaxed = true) {
        every { isFinishing } returns false
        every { isDestroyed } returns false
        every { isChangingConfigurations } returns false
    }

    private fun controllerWith(
        dataStore: AdsSettingsRepository,
        adsSdkInitializer: AdsSdkInitializer = initializer,
        canRequestAds: StateFlow<Boolean> = MutableStateFlow(value = true),
    ): AppOpenAdController = AppOpenAdController(
        dispatchers = TestDispatchers(UnconfinedTestDispatcher()),
        adsSdkInitializer = adsSdkInitializer,
        adsSettingsRepository = dataStore,
        canRequestAds = canRequestAds,
    ).also(controllers::add)
}
