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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class PlaceholderModifierTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var loading by mutableStateOf(true)

    @Test
    fun `a placeholder keeps the size of the text it hides from screen readers`() {
        compose.setContent {
            MaterialTheme {
                ProvidePlaceholderState(visible = loading) {
                    Text(text = "Loaded text", modifier = Modifier.testTag("text").placeholder())
                }
            }
        }

        val placeholderBounds = compose.onNodeWithTag("text").getUnclippedBoundsInRoot()
        compose.onNodeWithText("Loaded text").assertDoesNotExist()
        compose.runOnIdle { loading = false }

        compose.onNodeWithText("Loaded text").assertIsDisplayed()
        assertEquals(placeholderBounds, compose.onNodeWithTag("text").getUnclippedBoundsInRoot())
    }

    @Test
    fun `a placeholder covers the content until it has loaded`() {
        compose.setContent {
            MaterialTheme {
                Box(modifier = Modifier.testTag("frame")) {
                    ProvidePlaceholderState(visible = loading) {
                        Box(modifier = Modifier.placeholder().background(Color.Red).size(40.dp))
                    }
                }
            }
        }

        assertNotEquals(android.graphics.Color.RED, middlePixel())
        compose.runOnIdle { loading = false }

        assertEquals(android.graphics.Color.RED, middlePixel())
    }

    @Test
    fun `the content keeps what it remembers when it has loaded`() {
        var created = 0
        compose.setContent {
            MaterialTheme {
                ProvidePlaceholderState(visible = loading) {
                    val number = remember { ++created }
                    Text(text = "Content $number")
                }
            }
        }
        compose.runOnIdle { loading = false }

        compose.onNodeWithText("Content 1").assertIsDisplayed()
    }

    private fun middlePixel(): Int {
        val bitmap = compose.onNodeWithTag("frame").captureToImage().asAndroidBitmap()
        return bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
    }
}
