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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.ItemListExposureConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.ScreenHost
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp")
class ToolExposureTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val telemetry = FakeTelemetryRepository()
    private val order = listOf(ToolkitTileIds.COMPASS, ToolkitTileIds.BUBBLE_LEVEL, ToolkitTileIds.SOS)

    /** The cards come in a different order from the workspace's; the reported index is the workspace's. */
    @Test
    fun aWorkspaceReportsTheCardsSeenAsItsListWithTheirSections() {
        compose.setContent {
            CompositionLocalProvider(LocalTelemetry provides telemetry) {
                ScreenHost(screen = TrackedScreen(name = "QuickTools")) {
                    val exposure = rememberToolExposure(workspace = "quick_tools", toolOrder = order)
                    CompositionLocalProvider(LocalToolExposure provides exposure) {
                        Column {
                            listOf(ToolkitTileIds.SOS, ToolkitTileIds.COMPASS).forEach { toolId ->
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .trackToolExposure(LocalToolExposure.current, toolId),
                                )
                            }
                        }
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(ItemListExposureConstants.SETTLE_MILLIS + 100)
        compose.waitForIdle()

        val items: List<AnalyticsItem> = telemetry.loggedEvents.single { it.name == "view_item_list" }.items
        assertEquals(listOf(ToolkitTileIds.COMPASS, ToolkitTileIds.SOS), items.map { it.itemId })
        assertEquals(listOf(0, 2), items.map { it.index })
        assertEquals(listOf("quick_tools", "quick_tools"), items.map { it.itemCategory })
        assertEquals(listOf("sensors", "system"), items.map { it.itemCategory2 })
        assertEquals(listOf("quick_tools", "quick_tools"), items.map { it.itemListId })
    }

    @Test
    fun withoutAWorkspaceACardKeepsItsTagButTracksNothing() {
        compose.setContent {
            CompositionLocalProvider(LocalTelemetry provides telemetry) {
                ScreenHost(screen = TrackedScreen(name = "QuickTools")) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .trackToolExposure(exposure = null, toolId = ToolkitTileIds.COMPASS),
                    )
                }
            }
        }
        compose.onNodeWithTag("tool_card_compass").assertIsDisplayed()
        compose.mainClock.advanceTimeBy(ItemListExposureConstants.SETTLE_MILLIS + 100)
        compose.waitForIdle()

        assertEquals(0, telemetry.loggedEvents.count { it.name == "view_item_list" })
    }
}
