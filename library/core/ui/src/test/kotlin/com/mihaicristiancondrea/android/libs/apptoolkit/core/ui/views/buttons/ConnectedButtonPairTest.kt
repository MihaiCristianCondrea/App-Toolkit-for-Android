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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ConnectedButtonPairTest {
    @get:Rule
    val compose = createComposeRule()

    private val longLabel = "Start cleaning everything that is safe to delete now"

    @Test
    fun `short labels share a row whichever one leads when stacked`() {
        val (start, end) = positions(endLabel = "Start", endFirstWhenStacked = true)

        assertEquals(start.y, end.y)
        assertTrue(start.x < end.x)
    }

    @Test
    fun `long labels stack with the first button on top`() {
        val (start, end) = positions(endLabel = longLabel, endFirstWhenStacked = false)

        assertTrue(start.y < end.y)
    }

    @Test
    fun `long labels stack with the second button on top when asked to`() {
        val (start, end) = positions(endLabel = longLabel, endFirstWhenStacked = true)

        assertTrue(end.y < start.y)
    }

    private fun positions(endLabel: String, endFirstWhenStacked: Boolean): Pair<Offset, Offset> {
        compose.setContent {
            ConnectedButtonPair(
                startLabel = "Not now",
                endLabel = endLabel,
                modifier = Modifier.width(320.dp),
                endFirstWhenStacked = endFirstWhenStacked,
                start = { modifier, _ -> Text(text = "Not now", modifier = modifier) },
                end = { modifier, _ -> Text(text = endLabel, modifier = modifier) },
            )
        }
        return position("Not now") to position(endLabel)
    }

    private fun position(label: String): Offset = compose.onNodeWithText(label).fetchSemanticsNode().positionInRoot
}
