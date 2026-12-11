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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ToolUsageTrackerTest {

    private val telemetry = FakeTelemetryRepository()
    private val sheets = OpenToolSheets()

    private fun surfaces(): List<String> = telemetry.loggedEvents
        .filter { it.name == ToolGa4Contract.EventName.TOOL_USED }
        .map { (it.params.getValue(ToolGa4Contract.Param.SURFACE) as AnalyticsValue.Str).value }

    private fun tracker(toolId: String) = ToolUsageTracker(telemetry, toolId, openSheets = sheets)

    @Test
    fun `a use with no sheet open happened on the card`() {
        tracker(ToolkitTileIds.COIN_FLIP).markUsed()

        assertEquals(listOf(ToolGa4Contract.ToolUseSurface.CARD), surfaces())
    }

    @Test
    fun `a use while the tool's sheet is open happened in the sheet`() {
        val tracker = tracker(ToolkitTileIds.COIN_FLIP)
        sheets.opened(ToolkitTileIds.COIN_FLIP)
        tracker.markUsed()
        sheets.closed(ToolkitTileIds.COIN_FLIP)
        tracker.endSession()
        tracker.markUsed()

        assertEquals(
            listOf(ToolGa4Contract.ToolUseSurface.SHEET, ToolGa4Contract.ToolUseSurface.CARD),
            surfaces(),
        )
    }

    @Test
    fun `another tool's open sheet does not make a card use a sheet use`() {
        sheets.opened(ToolkitTileIds.DICE_ROLL)

        tracker(ToolkitTileIds.COIN_FLIP).markUsed()

        assertEquals(listOf(ToolGa4Contract.ToolUseSurface.CARD), surfaces())
    }

    @Test
    fun `SOS and Morse share one sheet`() {
        sheets.opened(ToolkitTileIds.MORSE)

        assertTrue(sheets.isOpen(ToolkitTileIds.SOS))
        sheets.closed(ToolkitTileIds.MORSE)
        assertFalse(sheets.isOpen(ToolkitTileIds.SOS))
    }

    @Test
    fun `a sheet shown twice at once stays open until both close`() {
        // An entering sheet can compose before the leaving one is disposed.
        sheets.opened(ToolkitTileIds.COMPASS)
        sheets.opened(ToolkitTileIds.COMPASS)
        sheets.closed(ToolkitTileIds.COMPASS)
        assertTrue(sheets.isOpen(ToolkitTileIds.COMPASS))

        sheets.closed(ToolkitTileIds.COMPASS)
        assertFalse(sheets.isOpen(ToolkitTileIds.COMPASS))
    }

    @Test
    fun `every use carries the tool, its workspace and the surface`() {
        tracker(ToolkitTileIds.RULER).markUsed()

        val event = telemetry.loggedEvents.single()
        assertEquals(AnalyticsValue.Str(ToolkitTileIds.RULER), event.params[ToolGa4Contract.Param.TOOL_ID])
        assertEquals(AnalyticsValue.Str("measure"), event.params[ToolGa4Contract.Param.WORKSPACE])
        assertEquals(emptySet(), ToolGa4ContractValidator.missingRequiredParams(event.name, event.params.keys))
    }
}
