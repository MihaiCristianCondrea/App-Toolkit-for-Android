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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class InertModifierTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `an inert element takes no touches and is hidden from screen readers`() {
        var clicks = 0
        var inert by mutableStateOf(false)
        compose.setContent {
            MaterialTheme {
                Box(modifier = Modifier.testTag("page").size(200.dp)) {
                    Box(modifier = if (inert) Modifier.inert() else Modifier) {
                        TextButton(onClick = { clicks++ }, modifier = Modifier.size(200.dp)) { Text(text = "Clean") }
                    }
                }
            }
        }
        compose.onNodeWithTag("page").performTouchInput { click() }
        compose.runOnIdle { inert = true }

        compose.onNodeWithTag("page").performTouchInput { click() }

        compose.onNodeWithText("Clean").assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, clicks) }
    }
}
