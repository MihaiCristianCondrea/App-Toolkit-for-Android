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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileCategoryData
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.ToolkitTilesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.TileRequestFeedback
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RequestQuickSettingsTileTest {

    @Test
    fun `skips launching when the host activity is unavailable`() = runTest {
        val repository = ControllableTilesRepository()
        val coordinator = QuickSettingsTileRequestCoordinator(repository)
        val shownFeedback = mutableListOf<TileRequestFeedback>()
        val finished = mutableListOf<Pair<String, TileRequestResult>>()

        coordinator.request(
            scope = this,
            requestKey = ToolkitTileIds.COIN_FLIP,
            canLaunchPrompt = { false },
            canShowFeedback = { true },
            showFeedback = shownFeedback::add,
            onFinished = { key, result -> finished += key to result },
        )
        advanceUntilIdle()

        assertTrue(repository.requestedKeys.isEmpty())
        assertTrue(shownFeedback.isEmpty())
        assertTrue(finished.isEmpty())
    }

    @Test
    fun `ignores duplicate requests for the same tile while one is in flight`() = runTest {
        val firstDeferred = CompletableDeferred<TileRequestResult>()
        val repository = ControllableTilesRepository(deferredByKey = mutableMapOf(ToolkitTileIds.COIN_FLIP to firstDeferred))
        val coordinator = QuickSettingsTileRequestCoordinator(repository)
        val shownFeedback = mutableListOf<TileRequestFeedback>()
        val finished = mutableListOf<Pair<String, TileRequestResult>>()

        repeat(2) {
            coordinator.request(
                scope = this,
                requestKey = ToolkitTileIds.COIN_FLIP,
                canLaunchPrompt = { true },
                canShowFeedback = { true },
                showFeedback = shownFeedback::add,
                onFinished = { key, result -> finished += key to result },
            )
        }
        advanceUntilIdle()

        assertEquals(listOf(ToolkitTileIds.COIN_FLIP), repository.requestedKeys)

        val expected: TileRequestResult = TileRequestResult.Added("com.example/.CoinFlipTileService")
        firstDeferred.complete(expected)
        advanceUntilIdle()

        assertEquals(listOf(ToolkitTileIds.COIN_FLIP to expected), finished)
        assertEquals(listOf(R.string.tiles_add_result_added), shownFeedback.map { it.messageResId })
    }

    @Test
    fun `superseding request ignores obsolete completion from the earlier request`() = runTest {
        val coinDeferred = CompletableDeferred<TileRequestResult>()
        val diceDeferred = CompletableDeferred<TileRequestResult>()
        val repository = ControllableTilesRepository(
            deferredByKey = mutableMapOf(
                ToolkitTileIds.COIN_FLIP to coinDeferred,
                ToolkitTileIds.DICE_ROLL to diceDeferred,
            ),
        )
        val coordinator = QuickSettingsTileRequestCoordinator(repository)
        val finished = mutableListOf<Pair<String, TileRequestResult>>()

        coordinator.request(
            scope = this,
            requestKey = ToolkitTileIds.COIN_FLIP,
            canLaunchPrompt = { true },
            canShowFeedback = { true },
            showFeedback = {},
            onFinished = { key, result -> finished += key to result },
        )
        advanceUntilIdle()

        coordinator.request(
            scope = this,
            requestKey = ToolkitTileIds.DICE_ROLL,
            canLaunchPrompt = { true },
            canShowFeedback = { true },
            showFeedback = {},
            onFinished = { key, result -> finished += key to result },
        )
        advanceUntilIdle()

        val expected: TileRequestResult = TileRequestResult.Added("com.example/.DiceRollTileService")
        coinDeferred.complete(TileRequestResult.Failed)
        diceDeferred.complete(expected)
        advanceUntilIdle()

        assertEquals(
            listOf(ToolkitTileIds.DICE_ROLL to expected),
            finished,
        )
    }

    @Test
    fun `cancel drops late completion without feedback or callbacks`() = runTest {
        val deferred = CompletableDeferred<TileRequestResult>()
        val repository = ControllableTilesRepository(deferredByKey = mutableMapOf(ToolkitTileIds.COUNTER to deferred))
        val coordinator = QuickSettingsTileRequestCoordinator(repository)
        val shownFeedback = mutableListOf<TileRequestFeedback>()
        val finished = mutableListOf<Pair<String, TileRequestResult>>()

        coordinator.request(
            scope = this,
            requestKey = ToolkitTileIds.COUNTER,
            canLaunchPrompt = { true },
            canShowFeedback = { true },
            showFeedback = shownFeedback::add,
            onFinished = { key, result -> finished += key to result },
        )
        advanceUntilIdle()

        coordinator.cancel()
        deferred.complete(TileRequestResult.Added("com.example/.CounterTileService"))
        advanceUntilIdle()

        assertTrue(shownFeedback.isEmpty())
        assertTrue(finished.isEmpty())
    }

    @Test
    fun `omits Toast when host activity is no longer available or user declined`() = runTest {
        val repository = ControllableTilesRepository(
            deferredByKey = mutableMapOf(
                ToolkitTileIds.COIN_FLIP to CompletableDeferred(TileRequestResult.Declined),
                ToolkitTileIds.COUNTER to CompletableDeferred(TileRequestResult.Added("c")),
            ),
        )
        val coordinator = QuickSettingsTileRequestCoordinator(repository)
        val shownFeedback = mutableListOf<TileRequestFeedback>()
        val finished = mutableListOf<Pair<String, TileRequestResult>>()

        coordinator.request(
            scope = this,
            requestKey = ToolkitTileIds.COIN_FLIP,
            canLaunchPrompt = { true },
            canShowFeedback = { true },
            showFeedback = shownFeedback::add,
            onFinished = { key, result -> finished += key to result },
        )
        advanceUntilIdle()

        coordinator.request(
            scope = this,
            requestKey = ToolkitTileIds.COUNTER,
            canLaunchPrompt = { true },
            canShowFeedback = { false },
            showFeedback = shownFeedback::add,
            onFinished = { key, result -> finished += key to result },
        )
        advanceUntilIdle()

        assertTrue(shownFeedback.isEmpty())
        assertEquals(
            listOf(
                ToolkitTileIds.COIN_FLIP to TileRequestResult.Declined,
                ToolkitTileIds.COUNTER to TileRequestResult.Added("c"),
            ),
            finished,
        )
    }

    private class ControllableTilesRepository(
        private val deferredByKey: MutableMap<String, CompletableDeferred<TileRequestResult>> = mutableMapOf(),
    ) : ToolkitTilesRepository {
        val requestedKeys = mutableListOf<String>()

        override fun tileCategories(): Flow<ImmutableList<ToolkitTileCategoryData>> = emptyFlow()
        override fun refreshTileCategories() = Unit
        override fun recordTileMembership(componentName: String, added: Boolean) = Unit
        override val expandedCategoryIds: Flow<Set<String>> = emptyFlow()
        override suspend fun saveExpandedCategoryIds(categoryIds: Set<String>) = Unit
        override suspend fun currentTileCategories(): ImmutableList<ToolkitTileCategoryData> = persistentListOf()

        override suspend fun requestAddTile(requestKey: String): TileRequestResult {
            requestedKeys += requestKey
            return deferredByKey.getValue(requestKey).await()
        }
    }
}
