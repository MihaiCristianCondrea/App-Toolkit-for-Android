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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.DefaultToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings.QuickSettingsTilesLocalDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class ToolkitTilesMembershipTest {
    @Test
    fun `confirmed membership updates flow through the repository`() = runTest {
        val source = FakeQuickSettingsTilesLocalDataSource()
        val repository = DefaultToolkitTilesRepository(
            FakeTorchRepository(),
            DefaultToolkitTilesPreferencesDataSource(FakePreferencesDataStore()),
            source,
        )
        repository.recordTileMembership("coin_flip", true)
        val added = repository.currentTileCategories().flatMap { it.tiles }.single { it.requestKey == "coin_flip" }
        assertEquals(ToolkitTileStatus.Added, added.status)
        repository.recordTileMembership("coin_flip", false)
        val removed = repository.currentTileCategories().flatMap { it.tiles }.single { it.requestKey == "coin_flip" }
        assertEquals(ToolkitTileStatus.NotAdded, removed.status)
    }

    @Test
    fun `requestAddTile records membership only for Added and AlreadyAdded results`() = runTest {
        val source = FakeQuickSettingsTilesLocalDataSource()
        val repository = DefaultToolkitTilesRepository(
            FakeTorchRepository(),
            DefaultToolkitTilesPreferencesDataSource(FakePreferencesDataStore()),
            source,
        )

        for (nonAdding in listOf(
            TileRequestResult.Declined,
            TileRequestResult.Failed,
            TileRequestResult.Unsupported,
            TileRequestResult.Unavailable,
        )) {
            source.nextRequestResult = nonAdding
            assertEquals(nonAdding, repository.requestAddTile("coin_flip"))
            val tile = repository.currentTileCategories().flatMap { it.tiles }.single { it.requestKey == "coin_flip" }
            assertEquals(ToolkitTileStatus.NotAdded, tile.status)
        }

        source.nextRequestResult = TileRequestResult.Added("coin_flip")
        assertEquals(TileRequestResult.Added("coin_flip"), repository.requestAddTile("coin_flip"))
        assertEquals(
            ToolkitTileStatus.Added,
            repository.currentTileCategories().flatMap { it.tiles }.single { it.requestKey == "coin_flip" }.status,
        )

        source.nextRequestResult = TileRequestResult.AlreadyAdded("dice_roll")
        assertEquals(TileRequestResult.AlreadyAdded("dice_roll"), repository.requestAddTile("dice_roll"))
        assertEquals(
            ToolkitTileStatus.Added,
            repository.currentTileCategories().flatMap { it.tiles }.single { it.requestKey == "dice_roll" }.status,
        )
    }

    private class FakeQuickSettingsTilesLocalDataSource : QuickSettingsTilesLocalDataSource {
        private val components = mutableSetOf<String>()
        var nextRequestResult: TileRequestResult = TileRequestResult.Declined

        override val supportsAddTileRequest: Boolean = true
        override suspend fun activeTileComponents(): Set<String> = components.toSet()
        override fun componentName(requestKey: String): String = requestKey
        override fun recordTileAdded(componentName: String, added: Boolean) {
            if (added) components.add(componentName) else components.remove(componentName)
        }

        override suspend fun requestAddTile(requestKey: String): TileRequestResult = nextRequestResult
    }
}
