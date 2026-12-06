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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toToolkitTileCategories
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions.LocalAdsEnabled
import kotlinx.collections.immutable.persistentListOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class QuickToolsScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun searchShowsMatchingWidgetsWithoutOldFilters() {
        val categories = listOf(
            ToolkitTileCategoryData(
                id = "sensors",
                tiles = persistentListOf(
                    ToolkitTileData(id = "compass", status = ToolkitTileStatus.Available),
                    ToolkitTileData(id = "bubble_level", status = ToolkitTileStatus.Available),
                ),
            ),
            ToolkitTileCategoryData(
                id = "system",
                tiles = persistentListOf(
                    ToolkitTileData(id = "flash_dimmer", status = ToolkitTileStatus.Available),
                    ToolkitTileData(id = "sos", status = ToolkitTileStatus.Available),
                ),
            ),
        ).toToolkitTileCategories()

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
                            searchQuery = "compass",
                        )
                    }
                }
            }
        }

        compose.onNodeWithText(text = "Compass", ignoreCase = true).assertIsDisplayed()
        compose.onAllNodesWithText(text = "Flashlight", ignoreCase = true).assertCountEquals(expectedSize = 0)
        compose.onAllNodesWithText(text = "All tools").assertCountEquals(expectedSize = 0)
    }
}
