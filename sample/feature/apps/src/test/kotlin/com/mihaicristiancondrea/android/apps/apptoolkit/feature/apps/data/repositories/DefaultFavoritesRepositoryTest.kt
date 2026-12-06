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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.data.repositories

import androidx.datastore.core.CorruptionException
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.data.local.DefaultFavoritesPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakeTelemetryRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DefaultFavoritesRepositoryTest {

    @Test
    fun `observeFavorites and toggleFavorite translate storage failures and recover`() = runTest {
        val store = FakePreferencesDataStore()
        val repository = DefaultFavoritesRepository(
            preferences = DefaultFavoritesPreferencesDataSource(dataStore = store),
            diagnostics = FakeTelemetryRepository(),
        )

        store.readFailure = IOException("disk read")
        assertEquals(
            StorageException.Reason.FAILED,
            assertFailsWith<StorageException> { repository.observeFavorites().first() }.reason,
        )

        store.readFailure = CorruptionException("corrupt")
        assertEquals(
            StorageException.Reason.CORRUPT,
            assertFailsWith<StorageException> { repository.observeFavorites().first() }.reason,
        )

        store.readFailure = null
        store.writeFailure = IOException("disk write")
        assertEquals(
            StorageException.Reason.FAILED,
            assertFailsWith<StorageException> { repository.toggleFavorite("com.example.app") }.reason,
        )

        store.writeFailure = null
        repository.toggleFavorite("com.example.app")
        assertEquals(setOf("com.example.app"), repository.observeFavorites().first())
    }

    @Test
    fun `observeFavorites preserves cancellation and programming errors`() = runTest {
        val store = FakePreferencesDataStore()
        val repository = DefaultFavoritesRepository(
            preferences = DefaultFavoritesPreferencesDataSource(dataStore = store),
            diagnostics = FakeTelemetryRepository(),
        )

        store.readFailure = CancellationException("cancelled")
        assertFailsWith<CancellationException> { repository.observeFavorites().collect() }

        store.readFailure = IllegalStateException("bug")
        assertFailsWith<IllegalStateException> { repository.observeFavorites().first() }
    }
}
