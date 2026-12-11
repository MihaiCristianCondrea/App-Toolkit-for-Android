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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.views

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MaterialColorsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.OpenToolSheets
import com.mihaicristiancondrea.android.apps.apptoolkit.ui.navigation.constants.AppNavigationConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.ClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics.ShellAnalytics
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

/** End-to-end host tests for opening Material Colors as an expanded sheet from Paint Chips. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [31], qualifiers = "w430dp-h900dp", application = Application::class)
class PaintChipsMaterialColorsSheetTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val telemetry = FakeTelemetryRepository()
    private lateinit var koin: KoinApplication
    private lateinit var originalIntent: Intent

    @Before
    fun setUp() {
        originalIntent = compose.activity.intent
        koin = koinApplication {
            modules(module { single<ClipboardRepository> { mockk(relaxed = true) } })
        }
    }

    @After
    fun tearDown() {
        // ActivityScenario matches the activity by intent on close(), so restore its launch intent.
        compose.activity.intent = originalIntent
        koin.close()
    }

    @Test
    fun `cold launch waits for workspace readiness before showing the expanded sheet`() {
        var workspaceReady by mutableStateOf(value = false)
        val selected = SystemColor(palette = SystemPalette.ACCENT2, shade = SystemShade.S700)
        compose.activity.intent = MaterialColorsLink.intentFor(
            packageName = context.packageName,
            color = selected,
        )

        compose.setContent {
            KoinIsolatedContext(context = koin) {
                MaterialTheme {
                    CompositionLocalProvider(LocalTelemetry provides telemetry) {
                        Text(text = "Active workspace")
                        PaintChipsMaterialColorsSheet(workspaceReady = workspaceReady)
                    }
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(text = "Active workspace").assertIsDisplayed()
        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_title))
            .assertDoesNotExist()
        assertFalse(OpenToolSheets.isOpen(ToolkitTileIds.MATERIAL_COLORS))
        assertEquals(0, toolOpenedEvents().size)

        compose.runOnIdle { workspaceReady = true }
        compose.waitForIdle()

        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_title))
            .assertIsDisplayed()
        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_android_accent_2))
            .assertIsDisplayed()
        compose.onNode(isSelected() and hasText("700", substring = true, ignoreCase = true))
            .assertIsDisplayed()
        assertTrue(OpenToolSheets.isOpen(ToolkitTileIds.MATERIAL_COLORS))

        assertEquals(1, appEntryEvents().size)
        assertEquals(
            AnalyticsValue.Str(AppNavigationConstants.PAINT_CHIPS_ENTRY_POINT),
            appEntryEvents().single().params[ShellAnalytics.Params.ENTRY_POINT],
        )
        assertEquals(1, toolOpenedEvents().size)
        assertWidgetToolOpened(toolOpenedEvents().single().params)
        assertNoColorValuesLogged()
    }

    @Test
    fun `warm launch opens over the active workspace and consecutive taps update in place`() {
        compose.activity.intent = Intent(Intent.ACTION_MAIN)

        compose.setContent {
            KoinIsolatedContext(context = koin) {
                MaterialTheme {
                    CompositionLocalProvider(LocalTelemetry provides telemetry) {
                        Text(text = "Current workspace")
                        PaintChipsMaterialColorsSheet(workspaceReady = true)
                    }
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(text = "Current workspace").assertIsDisplayed()
        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_title))
            .assertDoesNotExist()
        assertTrue(telemetry.loggedEvents.isEmpty())

        deliverNewIntent(
            MaterialColorsLink.intentFor(
                packageName = context.packageName,
                color = SystemColor(palette = SystemPalette.ACCENT1, shade = SystemShade.S500),
            ),
        )

        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_android_accent_1))
            .assertIsDisplayed()
        compose.onNode(isSelected() and hasText("500", substring = true, ignoreCase = true))
            .assertIsDisplayed()

        // Second tap while the sheet is already open updates in place without stacking another sheet.
        deliverNewIntent(
            MaterialColorsLink.intentFor(
                packageName = context.packageName,
                color = SystemColor(palette = SystemPalette.NEUTRAL2, shade = SystemShade.S900),
            ),
        )

        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_android_neutral_2))
            .assertIsDisplayed()
        assertEquals(1, compose.onAllNodes(isSelected()).fetchSemanticsNodes().size)
        compose.onNode(isSelected() and hasText("900", substring = true, ignoreCase = true))
            .assertIsDisplayed()

        assertEquals(2, appEntryEvents().size)
        assertEquals(1, toolOpenedEvents().size)
        assertWidgetToolOpened(toolOpenedEvents().single().params)
        assertNoColorValuesLogged()

        // One close tap returns straight to the underlying workspace.
        compose.onNodeWithContentDescription(
            label = context.getString(R.string.tool_dialog_close_content_description),
        ).performClick()
        compose.waitForIdle()

        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_title))
            .assertDoesNotExist()
        compose.onNodeWithText(text = "Current workspace").assertIsDisplayed()
        assertFalse(OpenToolSheets.isOpen(ToolkitTileIds.MATERIAL_COLORS))
    }

    @Test
    fun `system back dismisses the sheet and a later widget tap opens it again`() {
        compose.activity.intent = Intent(Intent.ACTION_MAIN)

        compose.setContent {
            KoinIsolatedContext(context = koin) {
                MaterialTheme {
                    CompositionLocalProvider(LocalTelemetry provides telemetry) {
                        Text(text = "Workspace underneath")
                        PaintChipsMaterialColorsSheet(workspaceReady = true)
                    }
                }
            }
        }
        compose.waitForIdle()

        deliverNewIntent(
            MaterialColorsLink.intentFor(
                packageName = context.packageName,
                color = SystemColor(palette = SystemPalette.ACCENT3, shade = SystemShade.S400),
            ),
        )
        compose.onNode(isSelected() and hasText("400", substring = true, ignoreCase = true))
            .assertIsDisplayed()

        compose.runOnUiThread {
            val sheetDialog = ShadowDialog.getLatestDialog()
            assertTrue(sheetDialog != null && sheetDialog.isShowing)
            @Suppress("DEPRECATION")
            sheetDialog.onBackPressed()
        }
        compose.waitForIdle()

        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_title))
            .assertDoesNotExist()
        compose.onNodeWithText(text = "Workspace underneath").assertIsDisplayed()
        assertFalse(OpenToolSheets.isOpen(ToolkitTileIds.MATERIAL_COLORS))

        deliverNewIntent(
            MaterialColorsLink.intentFor(
                packageName = context.packageName,
                color = SystemColor(palette = SystemPalette.NEUTRAL1, shade = SystemShade.S100),
            ),
        )
        compose.onNode(isSelected() and hasText("100", substring = true, ignoreCase = true))
            .assertIsDisplayed()
        assertEquals(2, toolOpenedEvents().size)
    }

    @Test
    fun `malformed color links on launch and new intent are ignored safely`() {
        compose.activity.intent = Intent(
            MaterialColorsLink.ACTION_OPEN_SYSTEM_COLOR,
            "apptoolkit://system-color/UNKNOWN/500".toUri(),
        )

        compose.setContent {
            KoinIsolatedContext(context = koin) {
                MaterialTheme {
                    CompositionLocalProvider(LocalTelemetry provides telemetry) {
                        Text(text = "Workspace intact")
                        PaintChipsMaterialColorsSheet(workspaceReady = true)
                    }
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_title))
            .assertDoesNotExist()
        assertTrue(telemetry.loggedEvents.isEmpty())

        deliverNewIntent(
            Intent(
                MaterialColorsLink.ACTION_OPEN_SYSTEM_COLOR,
                "apptoolkit://system-color/A1/999".toUri(),
            ),
        )
        deliverNewIntent(
            Intent(
                Intent.ACTION_VIEW,
                "apptoolkit://system-color/A1/500".toUri(),
            ),
        )

        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_title))
            .assertDoesNotExist()
        compose.onNodeWithText(text = "Workspace intact").assertIsDisplayed()
        assertTrue(telemetry.loggedEvents.isEmpty())
    }

    @Test
    fun `recreation after dismissal does not reopen the sheet or repeat app_entry`() {
        val restorationTester = StateRestorationTester(composeTestRule = compose)
        compose.activity.intent = MaterialColorsLink.intentFor(
            packageName = context.packageName,
            color = SystemColor(palette = SystemPalette.ACCENT1, shade = SystemShade.S300),
        )

        restorationTester.setContent {
            KoinIsolatedContext(context = koin) {
                MaterialTheme {
                    CompositionLocalProvider(LocalTelemetry provides telemetry) {
                        Text(text = "Restored workspace")
                        PaintChipsMaterialColorsSheet(workspaceReady = true)
                    }
                }
            }
        }
        compose.waitForIdle()

        compose.onNodeWithContentDescription(
            label = context.getString(R.string.tool_dialog_close_content_description),
        ).performClick()
        compose.waitForIdle()
        assertEquals(1, appEntryEvents().size)

        restorationTester.emulateSavedInstanceStateRestore()
        compose.waitForIdle()

        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_title))
            .assertDoesNotExist()
        assertEquals(1, appEntryEvents().size)
        assertEquals(1, toolOpenedEvents().size)
    }

    @Test
    fun `recreation while open keeps the selected colour without repeating app_entry`() {
        val restorationTester = StateRestorationTester(composeTestRule = compose)
        compose.activity.intent = MaterialColorsLink.intentFor(
            packageName = context.packageName,
            color = SystemColor(palette = SystemPalette.ACCENT3, shade = SystemShade.S600),
        )

        restorationTester.setContent {
            KoinIsolatedContext(context = koin) {
                MaterialTheme {
                    CompositionLocalProvider(LocalTelemetry provides telemetry) {
                        PaintChipsMaterialColorsSheet(workspaceReady = true)
                    }
                }
            }
        }
        compose.waitForIdle()
        assertEquals(1, appEntryEvents().size)

        restorationTester.emulateSavedInstanceStateRestore()
        compose.waitForIdle()

        compose.onNodeWithText(text = context.getString(R.string.tool_material_colors_android_accent_3))
            .assertIsDisplayed()
        compose.onNode(isSelected() and hasText("600", substring = true, ignoreCase = true))
            .assertIsDisplayed()
        assertEquals(1, appEntryEvents().size)
        assertEquals(1, toolOpenedEvents().size)
    }

    private fun deliverNewIntent(intent: Intent) {
        compose.runOnUiThread {
            InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(compose.activity, intent)
        }
        compose.waitForIdle()
    }

    private fun appEntryEvents() = telemetry.loggedEvents.filter { it.name == ShellAnalytics.Events.APP_ENTRY }

    private fun toolOpenedEvents() = telemetry.loggedEvents.filter { it.name == "tool_opened" }

    private fun assertWidgetToolOpened(params: Map<String, AnalyticsValue>) {
        assertEquals(AnalyticsValue.Str(ToolkitTileIds.MATERIAL_COLORS), params["tool_id"])
        assertEquals(AnalyticsValue.Str("quick_tools"), params["workspace"])
        assertEquals(AnalyticsValue.Str("widget"), params["source"])
    }

    private fun assertNoColorValuesLogged() {
        val forbidden = setOf("A1", "A2", "A3", "N1", "N2", "500", "700", "900")
        telemetry.loggedEvents.forEach { event ->
            event.params.values.forEach { value ->
                if (value is AnalyticsValue.Str) {
                    assertFalse("Unexpected colour value in telemetry: ${value.value}", value.value in forbidden)
                }
            }
        }
    }
}
