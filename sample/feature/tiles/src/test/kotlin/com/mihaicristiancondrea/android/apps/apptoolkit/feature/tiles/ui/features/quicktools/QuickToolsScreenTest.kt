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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileCatalogue
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTileCategories
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.LocalAdsEnabled
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinIsolatedContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class QuickToolsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun universalSearchHidesAndRestoresTheFooter() {
        val categories = ToolkitTileCatalogue.CATEGORIES.toToolkitTileCategories()
        val query = mutableStateOf("dice")

        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(
                    LocalAdsEnabled provides false,
                    LocalTelemetry provides FakeTelemetryRepository(),
                ) {
                    LookaheadScope {
                        QuickToolsScreenContent(
                            state = ToolkitTilesUiState(categories = Loadable.Ready(value = categories)),
                            contentPadding = PaddingValues(all = 0.dp),
                            onEvent = {},
                            searchQuery = query.value,
                            footer = { Text(text = "Host footer") },
                        )
                    }
                }
            }
        }

        compose.onNodeWithText(text = "Dice Roll", ignoreCase = true).assertIsDisplayed()
        compose.onNodeWithText(text = "Host footer").assertDoesNotExist()
        compose.runOnIdle { query.value = "ruler" }
        compose.onNodeWithText(text = "Ruler").assertIsDisplayed()
        compose.runOnIdle { query.value = "morse" }
        compose.onAllNodesWithText(text = "Morse & SOS").assertCountEquals(expectedSize = 1)
        compose.runOnIdle { query.value = "" }
        compose.onNodeWithText(text = "Host footer").assertExists()
        compose.onAllNodesWithText(text = "All tools").assertCountEquals(expectedSize = 0)
    }

    @Test
    fun quickToolsCardOpensMaterialColorsDialogWithCardSource() {
        val telemetry = FakeTelemetryRepository()
        val koin = koinApplication {
            modules(
                module {
                    single<ClipboardRepository> { mockk(relaxed = true) }
                },
            )
        }
        val categories = ToolkitTileCatalogue.CATEGORIES.toToolkitTileCategories()

        try {
            compose.setContent {
                KoinIsolatedContext(context = koin) {
                    MaterialTheme {
                        CompositionLocalProvider(
                            LocalAdsEnabled provides false,
                            LocalTelemetry provides telemetry,
                        ) {
                            LookaheadScope {
                                QuickToolsScreenContent(
                                    state = ToolkitTilesUiState(categories = Loadable.Ready(value = categories)),
                                    contentPadding = PaddingValues(all = 0.dp),
                                    onEvent = {},
                                    searchQuery = "",
                                )
                            }
                        }
                    }
                }
            }
            compose.waitForIdle()

            val materialColorsTitle = compose.activity.getString(R.string.tool_material_colors_title)
            compose.onNode(hasScrollAction()).performScrollToNode(
                hasText(text = materialColorsTitle, ignoreCase = true),
            )
            compose.onNodeWithText(text = materialColorsTitle, ignoreCase = true).performClick()
            compose.waitForIdle()

            compose.onNodeWithText(
                text = compose.activity.getString(R.string.tool_material_colors_app_scheme),
            ).assertIsDisplayed()

            val opened = telemetry.loggedEvents.single {
                it.name == ToolGa4Contract.EventName.TOOL_OPENED
            }
            assertEquals(
                AnalyticsValue.Str(ToolkitTileIds.MATERIAL_COLORS),
                opened.params[ToolGa4Contract.Param.TOOL_ID],
            )
            assertEquals(
                AnalyticsValue.Str(ToolGa4Contract.ToolOpenSource.CARD),
                opened.params[ToolGa4Contract.Param.SOURCE],
            )
        } finally {
            koin.close()
        }
    }
}
