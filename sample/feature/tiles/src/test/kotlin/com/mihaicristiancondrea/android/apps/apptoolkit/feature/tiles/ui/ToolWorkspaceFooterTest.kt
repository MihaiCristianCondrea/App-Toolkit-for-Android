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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolWorkspace
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/** Quick Tools scrolls to its footer, the More apps section, when the App Icons widget asks. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w430dp-h800dp")
class ToolWorkspaceFooterTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun normalLaunchDoesNotScrollAutomatically() {
        val revealed = mutableListOf<Int>()
        compose.setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ToolWorkspace(
                        padding = PaddingValues(),
                        footer = { Text(text = "More apps", modifier = Modifier.testTag(tag = "footer")) },
                        revealFooterRequest = 0,
                        onFooterRevealed = { request -> revealed += request },
                    ) {
                        repeat(times = 16) { index ->
                            Box(modifier = Modifier.fillMaxWidth().height(height = 120.dp).testTag(tag = "row_$index"))
                        }
                    }
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithTag(testTag = "row_0").assertIsDisplayed()
        compose.onNodeWithTag(testTag = "footer").assertIsNotDisplayed()
        assertEquals(emptyList(), revealed)
    }

    @Test fun coldStartRevealRequestScrollsTheFooterIntoViewOnceLayoutIsReady() {
        var pendingRequest by mutableIntStateOf(value = 1)
        val revealed = mutableListOf<Int>()
        compose.setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ToolWorkspace(
                        padding = PaddingValues(),
                        footer = { Text(text = "More apps", modifier = Modifier.testTag(tag = "footer")) },
                        revealFooterRequest = pendingRequest,
                        onFooterRevealed = { request ->
                            revealed += request
                            pendingRequest = 0
                        },
                    ) {
                        repeat(times = 16) { index ->
                            Box(modifier = Modifier.fillMaxWidth().height(height = 120.dp).testTag(tag = "row_$index"))
                        }
                    }
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithTag(testTag = "footer").assertIsDisplayed()
        compose.onNodeWithTag(testTag = "row_0").assertIsNotDisplayed()
        assertEquals(listOf(1), revealed)
    }

    @Test fun delayedFooterAvailabilityWaitsForContentAndScrollsIntoView() {
        var pendingRequest by mutableIntStateOf(value = 1)
        var footerAvailable by mutableStateOf<Boolean?>(value = null)
        val revealed = mutableListOf<Int>()
        compose.setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ToolWorkspace(
                        padding = PaddingValues(),
                        footer = {
                            if (footerAvailable == true) {
                                Text(
                                    text = "More apps",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(height = 200.dp)
                                        .testTag(tag = "footer"),
                                )
                            }
                        },
                        revealFooterRequest = pendingRequest,
                        footerAvailable = footerAvailable,
                        onFooterRevealed = { request ->
                            revealed += request
                            pendingRequest = 0
                        },
                    ) {
                        repeat(times = 16) { index ->
                            Box(modifier = Modifier.fillMaxWidth().height(height = 120.dp).testTag(tag = "row_$index"))
                        }
                    }
                }
            }
        }
        compose.waitForIdle()

        // While the catalogue is still loading, stay at the top and keep the request pending.
        compose.onNodeWithTag(testTag = "row_0").assertIsDisplayed()
        compose.onNodeWithTag(testTag = "footer").assertDoesNotExist()
        assertEquals(emptyList(), revealed)

        compose.runOnIdle { footerAvailable = true }
        compose.waitForIdle()

        compose.onNodeWithTag(testTag = "footer").assertIsDisplayed()
        compose.onNodeWithTag(testTag = "row_0").assertIsNotDisplayed()
        assertEquals(listOf(1), revealed)
    }

    @Test fun unavailableFooterClearsTheRevealRequestWithoutScrolling() {
        var pendingRequest by mutableIntStateOf(value = 1)
        var footerAvailable by mutableStateOf<Boolean?>(value = null)
        val revealed = mutableListOf<Int>()
        compose.setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ToolWorkspace(
                        padding = PaddingValues(),
                        footer = {
                            if (footerAvailable == true) {
                                Text(text = "More apps", modifier = Modifier.testTag(tag = "footer"))
                            }
                        },
                        revealFooterRequest = pendingRequest,
                        footerAvailable = footerAvailable,
                        onFooterRevealed = { request ->
                            revealed += request
                            pendingRequest = 0
                        },
                    ) {
                        repeat(times = 16) { index ->
                            Box(modifier = Modifier.fillMaxWidth().height(height = 120.dp).testTag(tag = "row_$index"))
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        assertEquals(emptyList(), revealed)

        compose.runOnIdle { footerAvailable = false }
        compose.waitForIdle()

        compose.onNodeWithTag(testTag = "row_0").assertIsDisplayed()
        assertEquals(listOf(1), revealed)
    }

    @Test fun repeatedRevealRequestsScrollBackToTheFooter() {
        var pendingRequest by mutableIntStateOf(value = 0)
        val revealed = mutableListOf<Int>()
        compose.setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ToolWorkspace(
                        padding = PaddingValues(),
                        footer = { Text(text = "More apps", modifier = Modifier.testTag(tag = "footer")) },
                        revealFooterRequest = pendingRequest,
                        onFooterRevealed = { request ->
                            revealed += request
                            pendingRequest = 0
                        },
                    ) {
                        repeat(times = 16) { index ->
                            Box(modifier = Modifier.fillMaxWidth().height(height = 120.dp).testTag(tag = "row_$index"))
                        }
                    }
                }
            }
        }
        compose.onNodeWithTag(testTag = "footer").assertIsNotDisplayed()

        compose.runOnIdle { pendingRequest = 1 }
        compose.waitForIdle()
        compose.onNodeWithTag(testTag = "footer").assertIsDisplayed()
        assertEquals(listOf(1), revealed)

        // Scroll back to the top and send a second widget request.
        compose.onNode(matcher = hasScrollAction()).performScrollToNode(matcher = hasTestTag(testTag = "row_0"))
        compose.waitForIdle()
        compose.onNodeWithTag(testTag = "row_0").assertIsDisplayed()
        compose.onNodeWithTag(testTag = "footer").assertIsNotDisplayed()

        compose.runOnIdle { pendingRequest = 2 }
        compose.waitForIdle()
        compose.onNodeWithTag(testTag = "footer").assertIsDisplayed()
        assertEquals(listOf(1, 2), revealed)
    }

    @Test fun lateContentAboveFooterKeepsFooterVisibleUntilUserScrollsAway() {
        var pendingRequest by mutableIntStateOf(value = 1)
        var adLoaded by mutableStateOf(value = false)
        var secondAdLoaded by mutableStateOf(value = false)
        val revealed = mutableListOf<Int>()
        compose.setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ToolWorkspace(
                        padding = PaddingValues(),
                        footer = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(height = 220.dp)
                                    .testTag(tag = "footer"),
                            ) {
                                Text(text = "More apps")
                            }
                        },
                        revealFooterRequest = pendingRequest,
                        onFooterRevealed = { request ->
                            revealed += request
                            pendingRequest = 0
                        },
                    ) {
                        if (adLoaded) {
                            Box(modifier = Modifier.fillMaxWidth().height(height = 420.dp).testTag(tag = "ad_slot"))
                        }
                        if (secondAdLoaded) {
                            Box(modifier = Modifier.fillMaxWidth().height(height = 420.dp).testTag(tag = "second_ad_slot"))
                        }
                        repeat(times = 12) { index ->
                            Box(modifier = Modifier.fillMaxWidth().height(height = 120.dp).testTag(tag = "row_$index"))
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag(testTag = "footer").assertIsDisplayed()
        assertEquals(listOf(1), revealed)

        // Late content above the footer (such as a native ad) should not push More apps off-screen.
        compose.runOnIdle { adLoaded = true }
        compose.waitForIdle()
        compose.onNodeWithTag(testTag = "footer").assertIsDisplayed()

        // Once the user scrolls away, further layout growth must not pull them back down.
        compose.onNode(matcher = hasScrollAction()).performScrollToNode(matcher = hasTestTag(testTag = "row_0"))
        compose.waitForIdle()
        compose.onNodeWithTag(testTag = "row_0").assertIsDisplayed()
        compose.onNodeWithTag(testTag = "footer").assertIsNotDisplayed()

        compose.runOnIdle { secondAdLoaded = true }
        compose.waitForIdle()
        compose.onNodeWithTag(testTag = "footer").assertIsNotDisplayed()
    }

    @Test fun aWorkspaceWithoutAFooterIgnoresTheRequest() {
        var revealed = 0
        compose.setContent {
            MaterialTheme {
                ToolWorkspace(
                    padding = PaddingValues(),
                    revealFooterRequest = 1,
                    onFooterRevealed = { revealed++ },
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(height = 120.dp).testTag(tag = "row"))
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithTag(testTag = "row").assertIsDisplayed()
        assertEquals(0, revealed)
    }
}
