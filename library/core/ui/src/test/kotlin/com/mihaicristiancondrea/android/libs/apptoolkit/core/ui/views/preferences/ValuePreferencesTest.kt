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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.formatters.formatClock
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.DayOfWeek

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "en-rUS-w400dp-h900dp")
class ValuePreferencesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `a slider says its value in words, snaps to its step and saves it once`() {
        val saved = mutableListOf<Int>()
        compose.setContent {
            SliderPreference(
                title = "Limit",
                value = 80,
                range = 50..95,
                step = 5,
                valueText = { "$it% full" },
                onValueChange = saved::add,
            )
        }

        val slider = compose.onNodeWithContentDescription("Limit")
        slider.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "80% full"))
        slider.performSemanticsAction(SemanticsActions.SetProgress) { setProgress -> assertTrue(setProgress(66f)) }
        slider.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "65% full"))

        assertEquals(listOf(65), saved)
    }

    @Test
    fun `a value changed elsewhere moves the slider`() {
        var value by mutableIntStateOf(80)
        compose.setContent {
            SliderPreference(title = "Limit", value = value, range = 50..95, step = 5, valueText = { "$it" }, onValueChange = {})
        }

        value = 60
        compose.waitForIdle()

        compose.onNodeWithContentDescription("Limit")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "60"))
    }

    @Test
    fun `a connected choice marks the selected button and reports another`() {
        val chosen = mutableListOf<String>()
        compose.setContent {
            ConnectedChoicePreference(
                title = "Size",
                options = persistentListOf("Small", "Large"),
                selected = "Small",
                optionLabel = { it },
                onSelect = chosen::add,
                optionDescription = { "$it widget" },
            )
        }

        compose.onNodeWithContentDescription("Small widget").assertIsOn()
        compose.onNodeWithContentDescription("Large widget")
            .assertIsOff()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .performClick()

        assertEquals(listOf("Large"), chosen)
    }

    @Test
    fun `days start with the region's first day and toggle one at a time`() {
        val toggled = mutableListOf<DayOfWeek>()
        compose.setContent {
            DayPicker(title = "Days", selected = persistentSetOf(DayOfWeek.MONDAY), onToggle = toggled::add)
        }

        fun left(day: String) = compose.onNodeWithContentDescription(day).fetchSemanticsNode().positionInRoot.x
        compose.onNodeWithContentDescription("Monday").assertIsOn()
        compose.onNodeWithContentDescription("Sunday").assertIsOff().performClick()

        assertTrue(left("Sunday") < left("Monday"))
        assertEquals(listOf(DayOfWeek.SUNDAY), toggled)
    }

    @Test
    fun `a time opens the clock at its value and saves on confirm`() {
        val saved = mutableListOf<Int>()
        var clock = ""
        compose.setContent {
            clock = formatClock(minuteOfDay = 19 * 60 + 30)
            TimePreference(title = "Time", minuteOfDay = 19 * 60 + 30, onTimeSelected = saved::add)
        }

        compose.onNodeWithText(clock, useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Time").performClick()
        compose.onNodeWithText("OK").performClick()

        assertEquals(listOf(19 * 60 + 30), saved)
        compose.onNodeWithText("OK").assertDoesNotExist()
    }

    @Test
    fun `a disabled time cannot be pressed`() {
        compose.setContent { TimePreference(title = "Time", minuteOfDay = 0, onTimeSelected = {}, enabled = false) }

        compose.onNodeWithText("Time").assertIsNotEnabled()
    }
}
