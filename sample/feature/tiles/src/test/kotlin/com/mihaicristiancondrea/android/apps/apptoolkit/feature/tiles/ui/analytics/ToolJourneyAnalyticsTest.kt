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

import com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.data.validators.AppGa4ContractValidator
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.WaterEjectRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.watereject.WaterEjectToolViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.watereject.contracts.WaterEjectToolEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ToolJourneyAnalyticsTest {
    companion object {
        @JvmField @RegisterExtension val dispatcher = UnconfinedDispatcherExtension()
    }

    @Test
    fun toolSchemasHaveValidNamesAndNoForbiddenParameters() {
        ToolGa4Contract.requiredParamsByEvent.forEach { (name, params) ->
            assertTrue(AppGa4ContractValidator.isValidEventName(name), name)
            assertTrue(AppGa4ContractValidator.forbiddenParams(params).isEmpty(), name)
        }
    }

    @Test
    fun catalogueOpeningsHaveBoundedWorkspacesAndNoInputs() {
        val ids = ToolkitTileIds::class.java.fields.filter { it.type == String::class.java }
            .map { it.get(null) as String }
        assertTrue(ids.isNotEmpty())
        ids.forEach { id ->
            val event = toolOpenedEvent(id, ToolGa4Contract.ToolOpenSource.CARD)
            assertEquals(ToolGa4Contract.EventName.TOOL_OPENED, event.name)
            assertEquals(ToolGa4Contract.requiredParams(event.name), event.params.keys)
            assertEquals(AnalyticsValue.Str(id), event.params[ToolGa4Contract.Param.TOOL_ID])
            assertTrue(event.params[ToolGa4Contract.Param.WORKSPACE] in
                setOf("quick_tools", "measure", "play").map { AnalyticsValue.Str(it) })
            assertTrue(AppGa4ContractValidator.forbiddenParams(event.params.keys).isEmpty())
        }
        assertEquals(AnalyticsValue.Str("measure"), toolOpenedEvent(ToolkitTileIds.RULER, ToolGa4Contract.ToolOpenSource.SEARCH).params[ToolGa4Contract.Param.WORKSPACE])
        assertEquals(AnalyticsValue.Str("play"), toolOpenedEvent(ToolkitTileIds.DECISION_WHEEL, ToolGa4Contract.ToolOpenSource.CARD).params[ToolGa4Contract.Param.WORKSPACE])
    }

    @Test
    fun searchOpeningRecordsTheOriginWorkspaceAndActualTool() {
        val event = toolOpenedEvent(
            toolId = ToolkitTileIds.COMPASS,
            source = ToolGa4Contract.ToolOpenSource.SEARCH,
            workspace = "measure",
        )
        assertEquals(AnalyticsValue.Str(ToolkitTileIds.COMPASS), event.params[ToolGa4Contract.Param.TOOL_ID])
        assertEquals(AnalyticsValue.Str("measure"), event.params[ToolGa4Contract.Param.WORKSPACE])
        assertEquals(AnalyticsValue.Str("search"), event.params[ToolGa4Contract.Param.SOURCE])
    }

    @Test
    fun aToolCardIsAnItemOfItsWorkspaceWithItsCatalogueSection() {
        val item = toolItem(toolId = ToolkitTileIds.COMPASS, sectionId = "sensors", index = 0)

        assertEquals(ToolkitTileIds.COMPASS, item.itemId)
        assertEquals(ToolkitTileIds.COMPASS, item.itemName)
        assertEquals("quick_tools", item.itemCategory)
        assertEquals("sensors", item.itemCategory2)
        assertEquals(0, item.index)
    }

    @Test
    fun arbitraryUserTextCannotBecomeAJourneyDimension() {
        assertFailsWith<IllegalStateException> { toolOpenedEvent("private wheel choice", ToolGa4Contract.ToolOpenSource.CARD) }
        assertFailsWith<IllegalArgumentException> { toolOpenedEvent(ToolkitTileIds.RULER, "notification") }
        assertFailsWith<IllegalArgumentException> {
            toolCycleFinishedEvent(ToolkitTileIds.WATER_EJECT, "raw exception message")
        }
        ToolGa4Contract.ToolCycleOutcome.all.forEach { outcome ->
            val event = toolCycleFinishedEvent(ToolkitTileIds.WATER_EJECT, outcome)
            assertEquals(ToolGa4Contract.requiredParams(event.name), event.params.keys)
            assertEquals(AnalyticsValue.Str(outcome), event.params[ToolGa4Contract.Param.OUTCOME])
        }
    }

    @Test
    fun duplicateStartAndIdleStopDoNotDuplicateCycleResults() {
        val telemetry = FakeTelemetryRepository()
        var starts = 0
        val source = object : WaterEjectRepository {
            override suspend fun playCycle(onSecond: (Int) -> Unit) {
                starts++
                onSecond(30)
                delay(30_000)
                onSecond(0)
            }
        }
        val model = WaterEjectToolViewModel(source, telemetry)
        model.onEvent(WaterEjectToolEvent.Stop)
        assertTrue(telemetry.loggedEvents.none { it.name == ToolGa4Contract.EventName.TOOL_CYCLE_FINISHED })
        model.onEvent(WaterEjectToolEvent.Start)
        model.onEvent(WaterEjectToolEvent.Start)
        assertEquals(1, starts)
        model.onEvent(WaterEjectToolEvent.Stop)
        model.onEvent(WaterEjectToolEvent.Stop)
        model.onEvent(WaterEjectToolEvent.Start)
        dispatcher.testDispatcher.scheduler.advanceUntilIdle()
        val results = telemetry.loggedEvents.filter { it.name == ToolGa4Contract.EventName.TOOL_CYCLE_FINISHED }
        assertEquals(listOf("cancelled", "completed"), results.map {
            (it.params.getValue(ToolGa4Contract.Param.OUTCOME) as AnalyticsValue.Str).value
        })
        assertEquals(2, telemetry.loggedEvents.count { it.name == ToolGa4Contract.EventName.TOOL_USED })
        results.forEach { assertEquals(ToolGa4Contract.requiredParams(it.name), it.params.keys) }
    }

    @Test
    fun failureBeforePlaybackIsNotSuccessfulToolUse() {
        val telemetry = FakeTelemetryRepository()
        val source = object : WaterEjectRepository {
            override suspend fun playCycle(onSecond: (Int) -> Unit) { error("private hardware detail") }
        }
        val model = WaterEjectToolViewModel(source, telemetry)
        model.onEvent(WaterEjectToolEvent.Start)
        assertTrue(model.state.value.failed)
        assertTrue(telemetry.loggedEvents.none { it.name == ToolGa4Contract.EventName.TOOL_USED })
        val result = telemetry.loggedEvents.single { it.name == ToolGa4Contract.EventName.TOOL_CYCLE_FINISHED }
        assertEquals(AnalyticsValue.Str("failed"), result.params[ToolGa4Contract.Param.OUTCOME])
        assertEquals(ToolGa4Contract.requiredParams(result.name), result.params.keys)
    }

    @Test
    fun audioFocusCancellationIsNotFailureOrCompletion() {
        val telemetry = FakeTelemetryRepository()
        val source = object : WaterEjectRepository {
            override suspend fun playCycle(onSecond: (Int) -> Unit) {
                onSecond(30)
                throw CancellationException("focus lost")
            }
        }
        val model = WaterEjectToolViewModel(source, telemetry)
        model.onEvent(WaterEjectToolEvent.Start)
        assertTrue(!model.state.value.running && !model.state.value.failed)
        val result = telemetry.loggedEvents.single { it.name == ToolGa4Contract.EventName.TOOL_CYCLE_FINISHED }
        assertEquals(AnalyticsValue.Str("cancelled"), result.params[ToolGa4Contract.Param.OUTCOME])
    }

    @Test
    fun stopBeforeThePlaybackJobStartsStillReportsOneCancellation() {
        val telemetry = FakeTelemetryRepository()
        val scheduler = dispatcher.testDispatcher.scheduler
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
        var starts = 0
        val source = object : WaterEjectRepository {
            override suspend fun playCycle(onSecond: (Int) -> Unit) { starts++ }
        }
        val model = WaterEjectToolViewModel(source, telemetry)
        model.onEvent(WaterEjectToolEvent.Start)
        model.onEvent(WaterEjectToolEvent.Stop)
        scheduler.advanceUntilIdle()
        assertEquals(0, starts)
        assertTrue(telemetry.loggedEvents.none { it.name == ToolGa4Contract.EventName.TOOL_USED })
        val result = telemetry.loggedEvents.single { it.name == ToolGa4Contract.EventName.TOOL_CYCLE_FINISHED }
        assertEquals(AnalyticsValue.Str("cancelled"), result.params[ToolGa4Contract.Param.OUTCOME])
    }
}
