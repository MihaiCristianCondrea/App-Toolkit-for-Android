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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.screens.NoDataScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.slots.NoDataAdContent
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.R
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.di.constants.AdsQualifiers
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.LocalAdsEnabled
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.annotation.Config

/** Exercises the ad defaults used by scaffold content without an initialized ads SDK. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class NativeAdPlacementTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun bottom_banner_requires_opt_in_without_resolving_ad_dependencies() {
        val visibility = mutableListOf<Boolean>()
        compose.setContent {
            BottomAppBarNativeAdBanner(
                modifier = Modifier.testTag("native-banner"),
                adUnitId = "unused-unit-id",
                onAdLoaded = visibility::add,
            )
        }

        compose.onNodeWithTag("native-banner").assertDoesNotExist()
        compose.runOnIdle { assertEquals(listOf(false), visibility) }
    }

    @Test
    fun opting_in_renders_the_preview_and_disabling_removes_it() {
        val enabled = mutableStateOf(true)
        val visibility = mutableListOf<Boolean>()
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    BottomAppBarNativeAdBanner(
                        modifier = Modifier.testTag("native-banner"),
                        adUnitId = "preview-unit-id",
                        enabled = enabled.value,
                        onAdLoaded = visibility::add,
                    )
                }
            }
        }

        compose.onNodeWithTag("native-banner").assertIsDisplayed()
        compose.runOnIdle { enabled.value = false }
        compose.onNodeWithTag("native-banner").assertDoesNotExist()
        compose.runOnIdle { assertEquals(listOf(false), visibility) }
    }

    @Test
    fun the_empty_state_keeps_its_native_ad_enabled_by_default() {
        compose.setContent {
            KoinIsolatedContext(context = noDataAdBinding()) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    NoDataScreen(message = "No content")
                }
            }
        }

        compose.onNodeWithText(compose.activity.getString(R.string.sponsored_ad_label_plain))
            .assertIsDisplayed()
    }

    @Test
    fun a_screen_s_own_ad_replaces_the_default_one_while_ads_are_enabled() {
        compose.setContent {
            KoinIsolatedContext(context = noDataAdBinding()) {
                CompositionLocalProvider(LocalAdsEnabled provides true) {
                    NoDataScreen(message = "No content", adContent = { Text(text = "House ad") })
                }
            }
        }

        compose.onNodeWithText("House ad").assertExists()
        compose.onNodeWithText(compose.activity.getString(R.string.sponsored_ad_label_plain))
            .assertDoesNotExist()
    }

    @Test
    fun a_screen_s_own_ad_follows_the_ads_preference() {
        compose.setContent {
            KoinIsolatedContext(context = noDataAdBinding()) {
                CompositionLocalProvider(LocalAdsEnabled provides false) {
                    NoDataScreen(message = "No content", adContent = { Text(text = "House ad") })
                }
            }
        }

        compose.onNodeWithText("No content").assertIsDisplayed()
        compose.onNodeWithText("House ad").assertDoesNotExist()
    }

    @Test
    fun no_ad_shows_when_the_screen_turns_it_off() {
        compose.setContent {
            KoinIsolatedContext(context = noDataAdBinding()) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalAdsEnabled provides true) {
                    Column {
                        NoDataScreen(message = "Default off", showAd = false)
                        NoDataScreen(message = "Custom off", showAd = false, adContent = { Text(text = "House ad") })
                    }
                }
            }
        }

        compose.onNodeWithText("Custom off").assertExists()
        compose.onNodeWithText("House ad").assertDoesNotExist()
        compose.onNodeWithText(compose.activity.getString(R.string.sponsored_ad_label_plain))
            .assertDoesNotExist()
    }

    @Test
    fun default_ad_surface_preserves_material_card_content_color_under_dynamic_scheme() {
        var surfaceContentColor = Color.Unspecified
        var expectedCardContentColor = Color.Unspecified

        compose.setContent {
            val scheme = dynamicLightColorScheme(compose.activity)
            MaterialTheme(colorScheme = scheme) {
                expectedCardContentColor = CardDefaults.cardColors().contentColor
                NativeAdSurface {
                    surfaceContentColor = LocalContentColor.current
                }
            }
        }

        compose.runOnIdle {
            assertEquals(expectedCardContentColor, surfaceContentColor)
        }
    }

    /**
     * Binds the no-data ad as `adsIntegrationModule` does, with its ad unit, in an application of
     * its own: Compose keeps the first global Koin it resolves, so each test isolates its graph.
     */
    private fun noDataAdBinding(): KoinApplication =
        koinApplication {
            modules(
                module {
                    single(qualifier = named(name = AdsQualifiers.NO_DATA_NATIVE_AD)) {
                        AdsConfig(bannerAdUnitId = "preview-unit-id")
                    }
                    single<NoDataAdContent> {
                        NoDataAdContent { modifier, adContent -> NoDataAdSlot(modifier = modifier, adContent = adContent) }
                    }
                },
            )
        }
}
