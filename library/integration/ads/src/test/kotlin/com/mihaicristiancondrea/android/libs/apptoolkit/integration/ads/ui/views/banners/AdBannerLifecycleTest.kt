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

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class AdBannerLifecycleTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun disabling_ads_keeps_rendered_ad_view_valid_during_exit_animation_and_destroys_once() {
        var showAds by mutableStateOf(true)
        var inComposition by mutableStateOf(true)
        var destroyCalls = 0
        val callbacks = mutableListOf<AdLoadCallback<BannerAd>>()

        compose.mainClock.autoAdvance = false
        compose.setContent {
            if (inComposition) {
                AdBannerContent(
                    modifier = Modifier.testTag("ad-banner"),
                    adsConfig = AdsConfig(bannerAdUnitId = "banner-unit-1"),
                    showAds = showAds,
                    isSdkInitialized = true,
                    adViewFactory = { context ->
                        spyk(AdView(context)).also { view ->
                            every { view.destroy() } answers { destroyCalls++ }
                        }
                    },
                    requestBanner = { _, _, callback -> callbacks += callback },
                )
            }
        }

        compose.mainClock.advanceTimeByFrame()
        compose.runOnIdle {
            callbacks.single().onAdLoaded(mockk(relaxed = true))
        }
        compose.mainClock.advanceTimeBy(1_000L)
        compose.onNodeWithTag("ad-banner").assertExists()
        assertEquals(0, destroyCalls)

        // Flip showAds to false: shrinkVertically() begins its exit animation while activeEntry becomes null.
        showAds = false
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeBy(50L)

        // During the exit animation, the view must still exist without crashing and must not be destroyed yet.
        compose.onNodeWithTag("ad-banner").assertExists()
        assertEquals(0, destroyCalls)

        // Advance past the end of shrinkVertically(): AnimatedVisibility disposes its content and destroys once.
        compose.mainClock.advanceTimeBy(1_000L)
        compose.onNodeWithTag("ad-banner").assertDoesNotExist()
        assertEquals(1, destroyCalls)

        // Disposing the parent composable afterwards must not destroy the same AdView a second time.
        inComposition = false
        compose.mainClock.advanceTimeByFrame()
        assertEquals(1, destroyCalls)
    }

    @Test
    fun unloaded_ad_view_is_destroyed_once_when_hidden() {
        var showAds by mutableStateOf(true)
        var destroyCalls = 0

        compose.setContent {
            AdBannerContent(
                adsConfig = AdsConfig(bannerAdUnitId = "banner-unit-1"),
                showAds = showAds,
                isSdkInitialized = true,
                adViewFactory = { context ->
                    spyk(AdView(context)).also { view ->
                        every { view.destroy() } answers { destroyCalls++ }
                    }
                },
                requestBanner = { _, _, _ -> },
            )
        }

        compose.waitForIdle()
        assertEquals(0, destroyCalls)

        showAds = false
        compose.waitForIdle()
        assertEquals(1, destroyCalls)
    }
}
