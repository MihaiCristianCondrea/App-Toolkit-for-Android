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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.screens

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The page keeps its end and its button above the shell's bottom bar, or the system's once that has hidden. */
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [36], qualifiers = "w360dp-h640dp")
class StatusPageTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `the end of the page clears the system bar once the bottom bar has hidden`() {
        show(bottomBar = 0.dp, hasAction = false)

        assertEquals(64f, clearance("content"), 1f)
    }

    @Test
    fun `the end of the page clears the bottom bar without adding the system bar twice`() {
        show(bottomBar = 128.dp, hasAction = false)

        assertEquals(144f, clearance("content"), 1f)
    }

    @Test
    fun `the button stays above the system bar once the bottom bar has hidden`() {
        show(bottomBar = 0.dp, hasAction = true)

        assertEquals(60f, clearance("action"), 1f)
        assertEquals(clearance("action") + 84f, clearance("content"), 1f)
    }

    @Test
    fun `the button stays above the bottom bar without adding the system bar twice`() {
        show(bottomBar = 128.dp, hasAction = true)

        assertEquals(140f, clearance("action"), 1f)
        assertEquals(clearance("action") + 84f, clearance("content"), 1f)
    }

    /** How far above the window's bottom edge the tagged part ends, in dp. */
    private fun clearance(tag: String): Float {
        val window = compose.onRoot().fetchSemanticsNode().boundsInRoot.bottom
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        return (window - node.positionInRoot.y - node.size.height) / compose.density.density
    }

    /** Shows a page longer than the window, scrolled to its end, over a system bar of 48 dp. */
    private fun show(bottomBar: Dp, hasAction: Boolean) {
        compose.setContent {
            MaterialTheme {
                StatusPage(
                    modifier = Modifier.consumeWindowInsets(PaddingValues(bottom = bottomBar)),
                    contentPadding = PaddingValues(bottom = bottomBar),
                    action = if (hasAction) ({ Box(Modifier.fillMaxWidth().height(56.dp).testTag("action")) }) else null,
                ) {
                    Box(Modifier.fillMaxWidth().height(900.dp).testTag("content"))
                }
            }
        }
        compose.runOnUiThread {
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, with(compose.density) { 48.dp.roundToPx() }))
                .build()
            ViewCompat.dispatchApplyWindowInsets(compose.activity.window.decorView, insets)
        }
        repeat(4) {
            compose.onNode(hasScrollAction()).performTouchInput { swipeUp() }
            compose.waitForIdle()
        }
    }
}
