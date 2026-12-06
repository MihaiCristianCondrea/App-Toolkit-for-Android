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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.FakeToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings.QuickSettingsTilesLocalDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.ToolkitTileStatus
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AdditionalToolsCatalogTest {
    @Test
    fun `the catalog leaves workspace tools out and keeps the bell in toys`() = runTest {
        val source = object : QuickSettingsTilesLocalDataSource {
            override val supportsAddTileRequest = true
            override suspend fun activeTileComponents() = emptySet<String>()
            override fun componentName(requestKey: String) = requestKey
            override fun recordTileAdded(componentName: String, added: Boolean) = Unit
            override suspend fun requestAddTile(requestKey: String) = TileRequestResult.Unsupported
        }
        val repository = DefaultToolkitTilesRepository(
            torchRepository = FakeTorchRepository(),
            preferencesDataSource = FakeToolkitTilesPreferencesDataSource(),
            quickSettingsDataSource = source,
        )
        val categories = repository.currentTileCategories()
        val catalogIds = categories.filter { it.id !in setOf("chance", "measure", "toys") }.flatMap { it.tiles }.map { it.id }.toSet()

        assertFalse(ToolkitTileIds.PROTRACTOR in catalogIds)
        assertFalse(ToolkitTileIds.BILL_SPLITTER in catalogIds)
        assertFalse(ToolkitTileIds.UNIT_CONVERTER in catalogIds)
        assertFalse(ToolkitTileIds.RANDOM_NUMBER in catalogIds)
        assertFalse(ToolkitTileIds.COUNTER in catalogIds)
        assertFalse(ToolkitTileIds.DICE_ROLL in catalogIds)
        assertFalse(ToolkitTileIds.DECISION_WHEEL in catalogIds)
        assertFalse(ToolkitTileIds.COIN_FLIP in catalogIds)
        assertTrue(ToolkitTileIds.WATER_EJECT in catalogIds)
        val bell = categories.single { it.id == "toys" }.tiles.single()
        assertEquals(ToolkitTileIds.BELL, bell.id)
        assertNull(bell.requestKey)
        assertEquals(ToolkitTileStatus.Available, bell.status)
    }
}
