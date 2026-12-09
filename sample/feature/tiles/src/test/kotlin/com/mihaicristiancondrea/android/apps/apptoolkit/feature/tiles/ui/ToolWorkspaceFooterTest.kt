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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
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

    @Test fun aRevealRequestScrollsTheFooterSectionIntoViewOnce() {
        var reveal by mutableStateOf(false)
        var revealed = 0
        compose.setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    ToolWorkspace(
                        padding = PaddingValues(),
                        footer = { Text(text = "More apps", modifier = Modifier.testTag("footer")) },
                        revealFooter = reveal,
                        onFooterRevealed = {
                            revealed++
                            reveal = false
                        },
                    ) {
                        repeat(16) { index -> Box(Modifier.fillMaxWidth().height(120.dp).testTag("row_$index")) }
                    }
                }
            }
        }
        compose.onNodeWithTag("footer").assertIsNotDisplayed()

        reveal = true
        compose.waitForIdle()

        compose.onNodeWithTag("footer").assertIsDisplayed()
        compose.onNodeWithTag("row_0").assertIsNotDisplayed()
        assertEquals(1, revealed)
    }

    @Test fun aWorkspaceWithoutAFooterIgnoresTheRequest() {
        var revealed = 0
        compose.setContent {
            MaterialTheme {
                ToolWorkspace(padding = PaddingValues(), revealFooter = true, onFooterRevealed = { revealed++ }) {
                    Box(Modifier.fillMaxWidth().height(120.dp).testTag("row"))
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithTag("row").assertIsDisplayed()
        assertEquals(0, revealed)
    }
}
