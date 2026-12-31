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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.banners

import android.util.Log
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.AdLoadReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.AdsUiLogTags
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.exceptions.AdSlotLoadException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.states.BannerAdRequestState
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AdBannerTest {

    private lateinit var diagnostics: FakeTelemetryRepository
    private lateinit var reporter: AdLoadReporter

    @BeforeEach
    fun setUp() {
        diagnostics = FakeTelemetryRepository()
        reporter = AdLoadReporter(
            diagnostics = diagnostics,
            buildInfo = BuildInfo(
                applicationId = "com.example.app",
                versionName = "1.0.0",
                versionCode = 1L,
                isDebugBuild = false,
            ),
        )
        mockkStatic(Log::class)
        every { Log.w(any(), any<String>()) } returns 0
        every { Log.w(any(), any<String>(), any()) } returns 0
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `active request load callback marks banner loaded`() {
        val callbacks = mutableListOf<AdLoadCallback<BannerAd>>()
        val state = BannerAdRequestState(
            postToMain = { block -> block() },
            requestBanner = { _, _, callback -> callbacks += callback },
        )

        state.load(
            adView = mockk<AdView>(relaxed = true),
            adsConfig = AdsConfig(bannerAdUnitId = "unit-1"),
            reporter = reporter,
        )
        assertFalse(state.isAdLoaded)

        callbacks.single().onAdLoaded(mockk(relaxed = true))

        assertTrue(state.isAdLoaded)
        assertTrue(diagnostics.breadcrumbs.isEmpty())
        assertTrue(diagnostics.nonFatals.isEmpty())
    }

    @Test
    fun `banner load failure routes diagnostics through AdLoadReporter`() {
        val callbacks = mutableListOf<AdLoadCallback<BannerAd>>()
        val state = BannerAdRequestState(
            postToMain = { block -> block() },
            requestBanner = { _, _, callback -> callbacks += callback },
        )

        state.load(
            adView = mockk<AdView>(relaxed = true),
            adsConfig = AdsConfig(bannerAdUnitId = "unit-1"),
            reporter = reporter,
        )

        val loadError = mockk<LoadAdError> {
            every { code } returns LoadAdError.ErrorCode.INVALID_REQUEST
            every { message } returns "Invalid banner unit"
        }
        callbacks.single().onAdFailedToLoad(loadError)

        assertFalse(state.isAdLoaded)
        assertEquals(1, diagnostics.breadcrumbs.size)
        assertEquals(AdsUiLogTags.AD_BANNER, diagnostics.breadcrumbs.single().second["slot"])
        assertEquals("unit-1", diagnostics.breadcrumbs.single().second["ad_unit_id"])
        assertEquals(1, diagnostics.nonFatals.size)
        assertTrue(diagnostics.nonFatals.single() is AdSlotLoadException)
    }

    @Test
    fun `banner startup exception routes through AdLoadReporter`() {
        val failure = IllegalStateException("SDK not ready")
        val state = BannerAdRequestState(
            postToMain = { block -> block() },
            requestBanner = { _, _, _ -> throw failure },
        )

        state.load(
            adView = mockk<AdView>(relaxed = true),
            adsConfig = AdsConfig(bannerAdUnitId = "unit-1"),
            reporter = reporter,
        )

        assertFalse(state.isAdLoaded)
        assertEquals(1, diagnostics.nonFatals.size)
        assertEquals(failure, diagnostics.nonFatals.single())
    }

    /**
     * Request 1 succeeds after request 2 replaced it: must be ignored.
     *
     * Request 1 fails late: must neither hide request 2 nor report a stale failure.
     */
    @Test
    fun `obsolete request callbacks cannot modify current banner state or report stale failures`() {
        val callbacks = mutableListOf<AdLoadCallback<BannerAd>>()
        val state = BannerAdRequestState(
            postToMain = { block -> block() },
            requestBanner = { _, _, callback -> callbacks += callback },
        )
        val adView = mockk<AdView>(relaxed = true)

        state.load(adView = adView, adsConfig = AdsConfig(bannerAdUnitId = "unit-1"), reporter = reporter)
        state.load(adView = adView, adsConfig = AdsConfig(bannerAdUnitId = "unit-2"), reporter = reporter)

        callbacks[0].onAdLoaded(mockk(relaxed = true))
        assertFalse(state.isAdLoaded)

        callbacks[1].onAdLoaded(mockk(relaxed = true))
        assertTrue(state.isAdLoaded)

        val staleError = mockk<LoadAdError> {
            every { code } returns LoadAdError.ErrorCode.INVALID_REQUEST
            every { message } returns "Stale error"
        }
        callbacks[0].onAdFailedToLoad(staleError)

        assertTrue(state.isAdLoaded)
        assertTrue(diagnostics.breadcrumbs.isEmpty())
        assertTrue(diagnostics.nonFatals.isEmpty())
    }

    /**
     * Callback arrives and queues its UI state update before disposal.
     *
     * Banner disposes before the posted runnable executes.
     *
     * A failure arriving after disposal is also ignored.
     */
    @Test
    fun `disposed request callbacks including queued main-thread work cannot mutate state`() {
        val callbacks = mutableListOf<AdLoadCallback<BannerAd>>()
        val queuedMainWork = mutableListOf<() -> Unit>()
        val state = BannerAdRequestState(
            postToMain = { block -> queuedMainWork += block },
            requestBanner = { _, _, callback -> callbacks += callback },
        )

        state.load(
            adView = mockk<AdView>(relaxed = true),
            adsConfig = AdsConfig(bannerAdUnitId = "unit-1"),
            reporter = reporter,
        )

        callbacks.single().onAdLoaded(mockk(relaxed = true))
        state.reset()
        queuedMainWork.forEach { runnable -> runnable() }

        assertFalse(state.isAdLoaded)

        val lateError = mockk<LoadAdError> {
            every { code } returns LoadAdError.ErrorCode.INVALID_REQUEST
            every { message } returns "Late failure"
        }
        callbacks.single().onAdFailedToLoad(lateError)
        queuedMainWork.last().invoke()

        assertFalse(state.isAdLoaded)
        assertTrue(diagnostics.breadcrumbs.isEmpty())
        assertTrue(diagnostics.nonFatals.isEmpty())
    }

    @Test
    fun `blank banner ad unit id skips loading`() {
        var requests = 0
        val state = BannerAdRequestState(
            postToMain = { block -> block() },
            requestBanner = { _, _, _ -> requests++ },
        )

        state.load(
            adView = mockk<AdView>(relaxed = true),
            adsConfig = AdsConfig(bannerAdUnitId = "   "),
            reporter = reporter,
        )

        assertEquals(0, requests)
        assertFalse(state.isAdLoaded)
        assertTrue(diagnostics.nonFatals.isEmpty())
    }
}
