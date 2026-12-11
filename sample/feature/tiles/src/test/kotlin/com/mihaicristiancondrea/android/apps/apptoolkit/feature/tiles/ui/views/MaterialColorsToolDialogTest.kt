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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.OpenToolSheets
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolGa4Contract
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellSearch
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states.ShellSearch
import io.mockk.mockk
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.annotation.Config

/** Expanded Material Colors bottom sheet behavior for both widget and normal openings. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [31], qualifiers = "w430dp-h900dp")
class MaterialColorsToolDialogTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val telemetry = FakeTelemetryRepository()
    private val clipboard: ClipboardRepository = mockk(relaxed = true)

    @Before
    fun setUpKoin() {
        startKoin { modules(module { single<ClipboardRepository> { clipboard } }) }
    }

    @After
    fun tearDownKoin() {
        stopKoin()
    }

    @Test
    fun `opening with a selected colour expands the sheet, copies swatches and reports widget source once`() {
        var addWidgetCalls = 0
        val selected = SystemColor(palette = SystemPalette.ACCENT2, shade = SystemShade.S700)

        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(
                    LocalTelemetry provides telemetry,
                    // Even with an ambient search query, a widget-selected dialog must report widget.
                    LocalShellSearch provides ShellSearch(initialQuery = "material"),
                ) {
                    MaterialColorsToolDialog(
                        onClose = {},
                        selected = selected,
                        onAddWidget = {
                            addWidgetCalls++
                            true
                        },
                    )
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(context.getString(R.string.tool_material_colors_title)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.tool_material_colors_android_accent_2)).assertIsDisplayed()
        val selectedSwatch = compose.onNode(isSelected() and hasText("700", substring = true, ignoreCase = true))
        selectedSwatch.assertIsDisplayed()
        selectedSwatch.performClick()
        verify(exactly = 1) { clipboard.copyText(label = any(), text = any()) }

        assertTrue(OpenToolSheets.isOpen(ToolkitTileIds.MATERIAL_COLORS))

        val openings = telemetry.loggedEvents.filter { it.name == ToolGa4Contract.EventName.TOOL_OPENED }
        assertEquals(1, openings.size)
        assertEquals(AnalyticsValue.Str(ToolkitTileIds.MATERIAL_COLORS), openings.single().params[ToolGa4Contract.Param.TOOL_ID])
        assertEquals(AnalyticsValue.Str("quick_tools"), openings.single().params[ToolGa4Contract.Param.WORKSPACE])
        assertEquals(AnalyticsValue.Str(ToolGa4Contract.ToolOpenSource.WIDGET), openings.single().params[ToolGa4Contract.Param.SOURCE])
        assertEquals(0, addWidgetCalls)
    }

    @Test
    fun `updating the selected colour while open scrolls in place without duplicating analytics`() {
        var selected by mutableStateOf<SystemColor?>(
            SystemColor(palette = SystemPalette.ACCENT1, shade = SystemShade.S500),
        )

        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalTelemetry provides telemetry) {
                    MaterialColorsToolDialog(
                        onClose = {},
                        selected = selected,
                        onAddWidget = null,
                    )
                }
            }
        }
        compose.waitForIdle()

        compose.onNode(isSelected() and hasText("500", substring = true, ignoreCase = true)).assertIsDisplayed()

        compose.runOnIdle {
            selected = SystemColor(palette = SystemPalette.NEUTRAL2, shade = SystemShade.S900)
        }
        compose.waitForIdle()

        compose.onNodeWithText(context.getString(R.string.tool_material_colors_android_neutral_2)).assertIsDisplayed()
        assertEquals(1, compose.onAllNodes(isSelected()).fetchSemanticsNodes().size)
        compose.onNode(isSelected() and hasText("900", substring = true, ignoreCase = true)).assertIsDisplayed()

        compose.runOnIdle {
            selected = SystemColor(palette = SystemPalette.NEUTRAL2, shade = SystemShade.S10)
        }
        compose.waitForIdle()

        assertEquals(1, compose.onAllNodes(isSelected()).fetchSemanticsNodes().size)
        compose.onNode(isSelected() and hasText("10", substring = true, ignoreCase = true)).assertIsDisplayed()

        val openings = telemetry.loggedEvents.filter { it.name == ToolGa4Contract.EventName.TOOL_OPENED }
        assertEquals(1, openings.size)
        assertEquals(AnalyticsValue.Str(ToolGa4Contract.ToolOpenSource.WIDGET), openings.single().params[ToolGa4Contract.Param.SOURCE])
    }

    @Test
    fun `closing via close button dismisses the sheet and clears open sheet registration`() {
        var open by mutableStateOf(value = true)

        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalTelemetry provides telemetry) {
                    if (open) {
                        MaterialColorsToolDialog(
                            onClose = { open = false },
                            selected = SystemColor(palette = SystemPalette.ACCENT1, shade = SystemShade.S500),
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        assertTrue(OpenToolSheets.isOpen(ToolkitTileIds.MATERIAL_COLORS))

        compose.onNodeWithContentDescription(
            label = context.getString(R.string.tool_dialog_close_content_description),
        ).performClick()
        compose.waitForIdle()

        assertFalse(open)
        assertFalse(OpenToolSheets.isOpen(ToolkitTileIds.MATERIAL_COLORS))
    }

    @Test
    fun `opening without a selected colour preserves card opening behavior and selects nothing`() {
        var addWidgetCalls = 0

        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalTelemetry provides telemetry) {
                    MaterialColorsToolDialog(
                        onClose = {},
                        onAddWidget = {
                            addWidgetCalls++
                            true
                        },
                    )
                }
            }
        }
        compose.waitForIdle()

        assertTrue(compose.onAllNodes(isSelected()).fetchSemanticsNodes().isEmpty())
        compose.onNodeWithText(context.getString(R.string.tool_material_colors_add_widget)).performClick()
        assertEquals(1, addWidgetCalls)

        val openings = telemetry.loggedEvents.filter { it.name == ToolGa4Contract.EventName.TOOL_OPENED }
        assertEquals(1, openings.size)
        assertEquals(AnalyticsValue.Str(ToolGa4Contract.ToolOpenSource.CARD), openings.single().params[ToolGa4Contract.Param.SOURCE])
    }
}
