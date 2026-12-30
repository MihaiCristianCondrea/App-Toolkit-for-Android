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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellSearch
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states.ShellSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class ToolSheetVisitTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val telemetry = FakeTelemetryRepository()
    private var shown by mutableStateOf(true)
    private var recompositions by mutableIntStateOf(0)

    private fun sources(): List<String> = telemetry.loggedEvents
        .filter { it.name == ToolGa4Contract.EventName.TOOL_OPENED }
        .map { (it.params.getValue(ToolGa4Contract.Param.SOURCE) as AnalyticsValue.Str).value }

    private fun showSheet(search: ShellSearch? = null) {
        compose.setContent {
            CompositionLocalProvider(LocalTelemetry provides telemetry, LocalShellSearch provides search) {
                if (shown) {
                    ToolSheetVisit(toolId = ToolkitTileIds.COMPASS)
                    Text("recomposed $recompositions")
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun openingASheetReportsItOnceFromItsCard() {
        showSheet()

        recompositions++
        compose.waitForIdle()

        assertEquals(listOf(ToolGa4Contract.ToolOpenSource.CARD), sources())
    }

    @Test
    fun aSheetOpenedFromSearchResultsComesFromSearch() {
        showSheet(search = ShellSearch(initialQuery = "comp"))

        assertEquals(listOf(ToolGa4Contract.ToolOpenSource.SEARCH), sources())
    }

    @Test
    fun theSheetCountsAsOpenWhileShownAndClosingAndReopeningIsANewOpening() {
        showSheet()
        assertTrue(OpenToolSheets.isOpen(ToolkitTileIds.COMPASS))

        shown = false
        compose.waitForIdle()
        assertFalse(OpenToolSheets.isOpen(ToolkitTileIds.COMPASS))

        shown = true
        compose.waitForIdle()
        assertEquals(listOf(ToolGa4Contract.ToolOpenSource.CARD, ToolGa4Contract.ToolOpenSource.CARD), sources())

        shown = false
        compose.waitForIdle()
    }

    @Test
    fun aWidgetSheetReportsWidgetSourceAndItsOwnWorkspaceEvenWhenSearchIsActive() {
        compose.setContent {
            CompositionLocalProvider(
                LocalTelemetry provides telemetry,
                LocalShellSearch provides ShellSearch(initialQuery = "colors"),
                LocalToolSearchWorkspace provides "measure",
            ) {
                ToolSheetVisit(
                    toolId = ToolkitTileIds.MATERIAL_COLORS,
                    source = ToolGa4Contract.ToolOpenSource.WIDGET,
                )
            }
        }
        compose.waitForIdle()

        val opened = telemetry.loggedEvents.single { it.name == ToolGa4Contract.EventName.TOOL_OPENED }
        assertEquals(AnalyticsValue.Str(ToolGa4Contract.ToolOpenSource.WIDGET), opened.params[ToolGa4Contract.Param.SOURCE])
        assertEquals(AnalyticsValue.Str("quick_tools"), opened.params[ToolGa4Contract.Param.WORKSPACE])
    }
}
