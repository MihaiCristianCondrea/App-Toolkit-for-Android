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

import android.app.Application
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.constrainHeight
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [36])
class TallestCellHeightModifierTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `every cell gets the height it needs at the width it is laid out with`() {
        var rowWidth by mutableIntStateOf(0)
        val missing = mutableListOf<String>()
        composeRule.setContent {
            Row(modifier = Modifier.exactWidth(rowWidth).tallestCellHeight(cells = 2)) {
                repeat(2) { index ->
                    WrappingCell(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onSqueezed = { width -> missing += "row $rowWidth, cell $index, width $width" },
                    )
                }
            }
        }

        for (width in 190..210) {
            rowWidth = width
            composeRule.waitForIdle()
        }

        assertEquals(emptyList<String>(), missing)
    }

    private fun Modifier.exactWidth(width: Int): Modifier = layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    /** Stands in for a card with text: below 100 pixels wide it needs a second line. */
    @Composable
    private fun WrappingCell(modifier: Modifier, onSqueezed: (width: Int) -> Unit) {
        Layout(modifier = modifier) { _, constraints ->
            val needed = if (constraints.maxWidth < 100) 40 else 20
            if (constraints.hasFixedHeight && constraints.maxHeight < needed) onSqueezed(constraints.maxWidth)
            layout(constraints.maxWidth, constraints.constrainHeight(needed)) {}
        }
    }
}
