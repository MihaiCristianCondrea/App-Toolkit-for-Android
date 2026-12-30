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
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.ToolkitTilesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.ToolkitTilesViewModel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.contracts.ToolkitTilesEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.ToolkitTilesFilter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.UnconfinedDispatcherExtension
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ToolkitTilesAnalyticsTest {

    companion object {
        @JvmField
        @RegisterExtension
        val dispatcherExtension = UnconfinedDispatcherExtension()

        private const val CATEGORY_ID: String = "decisions"
    }

    private val telemetryRepository = FakeTelemetryRepository()
    private val categories = MutableStateFlow<ImmutableList<ToolkitTileCategoryData>>(
        persistentListOf(ToolkitTileCategoryData(id = CATEGORY_ID, tiles = persistentListOf())),
    )
    private val repository: ToolkitTilesRepository = mockk(relaxed = true) {
        every { tileCategories() } returns categories
        every { expandedCategoryIds } returns MutableStateFlow(emptySet())
    }

    private fun viewModel() = ToolkitTilesViewModel(
        toolkitTilesRepository = repository,
        dispatchers = TestDispatchers(dispatcherExtension.testDispatcher),
        telemetryRepository = telemetryRepository,
    )

    private fun eventsNamed(name: String) =
        telemetryRepository.loggedEvents.filter { it.name == name }

    @Test
    fun `a tile request reports how Android answered it`() {
        val viewModel = viewModel()

        viewModel.onEvent(
            ToolkitTilesEvent.TileRequestFinished(
                requestKey = ToolkitTileIds.COUNTER,
                result = TileRequestResult.Declined,
            ),
        )

        val request = eventsNamed(ToolGa4Contract.EventName.QUICK_SETTINGS_TILE_REQUEST).single()
        assertEquals(
            AnalyticsValue.Str(ToolkitTileIds.COUNTER),
            request.params[ToolGa4Contract.Param.TILE_ID],
        )
        assertEquals(
            AnalyticsValue.Str(ToolGa4Contract.TileRequestOutcome.DECLINED),
            request.params[ToolGa4Contract.Param.OUTCOME],
        )
        verify { repository.refreshTileCategories() }
    }

    @Test
    fun `tapping add tile reports nothing until the request has an outcome`() {
        val viewModel = viewModel()
        telemetryRepository.loggedEvents.clear()

        viewModel.onEvent(ToolkitTilesEvent.AddTileClicked(requestKey = ToolkitTileIds.COUNTER))

        assertTrue(telemetryRepository.loggedEvents.isEmpty(), telemetryRepository.loggedEvents.toString())
    }

    @Test
    fun `filters and sections no longer report anything`() {
        val viewModel = viewModel()
        telemetryRepository.loggedEvents.clear()

        viewModel.onEvent(ToolkitTilesEvent.CategoryToggled(CATEGORY_ID))
        viewModel.onEvent(ToolkitTilesEvent.FilterSelected(ToolkitTilesFilter.entries.last()))

        assertTrue(telemetryRepository.loggedEvents.isEmpty(), telemetryRepository.loggedEvents.toString())
    }

    /** A new catalogue with the same number of tiles in the panel arrives too. */
    @Test
    fun `the tiles in Quick Settings are a user property, set again only when their number changes`() {
        val scheduler = dispatcherExtension.testDispatcher.scheduler
        fun measureWith(status: ToolkitTileStatus) = persistentListOf(
            ToolkitTileCategoryData(
                id = "measure",
                tiles = persistentListOf(ToolkitTileData(id = ToolkitTileIds.COUNTER, status = status)),
            ),
        )
        categories.value = measureWith(ToolkitTileStatus.Available)
        viewModel()
        scheduler.advanceUntilIdle()
        assertEquals("0", telemetryRepository.userProperties[ToolGa4Contract.UserProperty.QS_TILES_ADDED])

        telemetryRepository.userProperties.clear()
        categories.value = measureWith(ToolkitTileStatus.NotAdded)
        scheduler.advanceUntilIdle()
        assertTrue(telemetryRepository.userProperties.isEmpty(), "the same number is not set again")

        categories.value = measureWith(ToolkitTileStatus.Added)
        scheduler.advanceUntilIdle()
        assertEquals("1", telemetryRepository.userProperties[ToolGa4Contract.UserProperty.QS_TILES_ADDED])
    }

    @Test
    fun `every event satisfies the app GA4 contract`() {
        val viewModel = viewModel()
        viewModel.onEvent(ToolkitTilesEvent.CategoryToggled(CATEGORY_ID))
        viewModel.onEvent(ToolkitTilesEvent.FilterSelected(ToolkitTilesFilter.entries.last()))
        val results = listOf(
            TileRequestResult.Added(componentName = "com.example/.Tile"),
            TileRequestResult.AlreadyAdded(componentName = "com.example/.Tile"),
            TileRequestResult.Declined,
            TileRequestResult.Failed,
            TileRequestResult.Unsupported,
            TileRequestResult.Unavailable,
        )
        results.forEach { result ->
            viewModel.onEvent(ToolkitTilesEvent.TileRequestFinished(ToolkitTileIds.SOS, result))
        }

        telemetryRepository.loggedEvents.forEach { event ->
            assertTrue(AppGa4ContractValidator.isValidEventName(event.name), event.name)
            assertEquals(
                emptySet(),
                ToolGa4ContractValidator.missingRequiredParams(event.name, event.params.keys),
                event.name,
            )
            assertEquals(emptySet(), AppGa4ContractValidator.forbiddenParams(event.params.keys))
        }
    }
}
