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
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.ToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings.QuickSettingsTilesLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ToolkitTilesExpansionPersistenceTest {

    @Test
    fun `missing preference defaults to all categories collapsed while saved choices are restored`() =
        runTest {
            val storedIds = MutableStateFlow<Set<String>?>(null)
            val repository = repository(storedIds)

            assertEquals(emptySet(), repository.expandedCategoryIds.first())

            storedIds.value = setOf("sensors")

            assertEquals(setOf("sensors"), repository.expandedCategoryIds.first())

            storedIds.value = emptySet()

            assertEquals(emptySet(), repository.expandedCategoryIds.first())
        }

    @Test
    fun `saving expansion delegates the complete set to app storage`() = runTest {
        val preferencesDataSource = FakeToolkitTilesPreferencesDataSource()
        val repository = repository(preferencesDataSource)

        repository.saveExpandedCategoryIds(setOf("utilities", "system"))

        assertEquals(setOf("utilities", "system"), preferencesDataSource.savedIds.value)
    }

    @Test
    fun `a failed expansion write reaches the caller as a storage failure`() = runTest {
        val failing = object : ToolkitTilesPreferencesDataSource by FakeToolkitTilesPreferencesDataSource() {
            override suspend fun saveExpandedCategoryIds(categoryIds: Set<String>) {
                throw IOException("disk failure")
            }
        }

        assertFailsWith<StorageException> { repository(failing).saveExpandedCategoryIds(setOf("utilities")) }
    }

    @Test
    fun `a failed expansion read becomes a StorageException while cancellation and programming errors pass through`() =
        runTest {
            val ioFailing = object : ToolkitTilesPreferencesDataSource by FakeToolkitTilesPreferencesDataSource() {
                override val expandedCategoryIds: Flow<Set<String>?> = flow { throw IOException("read failed") }
            }
            val ioFailure = assertFailsWith<StorageException> { repository(ioFailing).expandedCategoryIds.first() }
            assertEquals(StorageException.Reason.FAILED, ioFailure.reason)

            val cancelled = object : ToolkitTilesPreferencesDataSource by FakeToolkitTilesPreferencesDataSource() {
                override val expandedCategoryIds: Flow<Set<String>?> = flow {
                    throw CancellationException("cancelled")
                }
            }
            assertFailsWith<CancellationException> { repository(cancelled).expandedCategoryIds.collect() }

            val buggy = object : ToolkitTilesPreferencesDataSource by FakeToolkitTilesPreferencesDataSource() {
                override val expandedCategoryIds: Flow<Set<String>?> = flow {
                    throw IllegalStateException("bug")
                }
            }
            assertFailsWith<IllegalStateException> { repository(buggy).expandedCategoryIds.first() }
        }

    private fun repository(storedIds: MutableStateFlow<Set<String>?>): ToolkitTilesRepository {
        return repository(FakeToolkitTilesPreferencesDataSource(storedIds))
    }

    private fun repository(
        preferencesDataSource: ToolkitTilesPreferencesDataSource,
    ): ToolkitTilesRepository =
        DefaultToolkitTilesRepository(
            torchRepository = mockk<TorchRepository>(relaxed = true),
            preferencesDataSource = preferencesDataSource,
            quickSettingsDataSource = mockk<QuickSettingsTilesLocalDataSource>(relaxed = true),
        )
}
