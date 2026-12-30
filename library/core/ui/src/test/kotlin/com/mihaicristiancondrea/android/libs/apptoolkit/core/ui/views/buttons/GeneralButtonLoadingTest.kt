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

import androidx.activity.ComponentActivity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonLoadingStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class GeneralButtonLoadingTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val search = IconSource.Vector(imageVector = Icons.Rounded.Search)
    private val button get() = compose.onNodeWithTag("button")
    private val isInProgress = hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)

    private fun show(content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { MaterialTheme(content = content) }
    }

    private fun nextFrames() {
        Snapshot.sendApplyNotifications()
        repeat(times = 2) { compose.mainClock.advanceTimeByFrame() }
    }

    @Test
    fun `the ring takes the icon's place without resizing the button`() {
        var loading by mutableStateOf(false)
        var style by mutableStateOf(ButtonLoadingStyle.Wavy)
        show {
            GeneralButton(
                onClick = {},
                modifier = Modifier.testTag("button"),
                label = "Delete",
                icon = search,
                loading = loading,
                loadingStyle = style,
            )
        }
        val idle = button.getUnclippedBoundsInRoot()
        button.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ProgressBarRangeInfo))
        loading = true
        ButtonLoadingStyle.entries.forEach { next ->
            style = next
            nextFrames()
            button.assert(isInProgress).assertTextEquals("Delete")
            assertEquals(idle, button.getUnclippedBoundsInRoot())
        }
    }

    @Test
    fun `a button without an icon makes room for the ring`() {
        var loading by mutableStateOf(false)
        show { GeneralButton(onClick = {}, modifier = Modifier.testTag("button"), label = "Send the report", loading = loading) }
        val idle = button.getUnclippedBoundsInRoot().width
        loading = true
        nextFrames()
        assertTrue(button.getUnclippedBoundsInRoot().width > idle)
    }

    @Test
    fun `an icon button keeps its description while it loads`() {
        show { GeneralButton(onClick = {}, modifier = Modifier.testTag("button"), icon = search, contentDescription = "Search", loading = true) }
        button.assert(isInProgress).assertContentDescriptionEquals("Search")
    }

    @Test
    fun `loading leaves clicks to enabled`() {
        var clicks = 0
        var enabled by mutableStateOf(true)
        show { GeneralButton(onClick = { clicks++ }, modifier = Modifier.testTag("button"), enabled = enabled, label = "Open", loading = true) }
        button.performClick()
        compose.mainClock.advanceTimeByFrame()
        assertEquals(1, clicks)
        enabled = false
        nextFrames()
        button.assertIsNotEnabled().performClick()
        assertEquals(1, clicks)
    }
}
