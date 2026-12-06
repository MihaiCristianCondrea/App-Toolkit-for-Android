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

import androidx.datastore.core.CorruptionException
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.DefaultToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.FakeToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.preferences.ToolkitTilesPreferencesDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CounterAndRulerStorageTest {

    @Test
    fun `counter repository translates read and write storage failures and preserves cancellation and bugs`() =
        runTest {
            val dispatchers = TestDispatchers(StandardTestDispatcher(testScheduler))
            val ioSource = object : ToolkitTilesPreferencesDataSource by FakeToolkitTilesPreferencesDataSource() {
                override val counterValue: Flow<Int> = flow { throw IOException("disk read") }
                override suspend fun incrementCounter() = throw IOException("disk write")
                override suspend fun decrementCounter() = throw IOException("disk write")
                override suspend fun resetCounter() = throw IOException("disk write")
            }
            val ioRepository = DefaultCounterRepository(
                preferencesDataSource = ioSource,
                dispatchers = dispatchers,
            )

            assertEquals(
                StorageException.Reason.FAILED,
                assertFailsWith<StorageException> { ioRepository.count.first() }.reason,
            )
            assertFailsWith<StorageException> { ioRepository.increment() }
            assertFailsWith<StorageException> { ioRepository.decrement() }
            assertFailsWith<StorageException> { ioRepository.reset() }

            val cancelledSource = object : ToolkitTilesPreferencesDataSource by FakeToolkitTilesPreferencesDataSource() {
                override val counterValue: Flow<Int> = flow { throw CancellationException("cancelled") }
            }
            assertFailsWith<CancellationException> {
                DefaultCounterRepository(cancelledSource, dispatchers).count.collect()
            }

            val bugSource = object : ToolkitTilesPreferencesDataSource by FakeToolkitTilesPreferencesDataSource() {
                override val counterValue: Flow<Int> = flow { throw IllegalStateException("bug") }
            }
            assertFailsWith<IllegalStateException> {
                DefaultCounterRepository(bugSource, dispatchers).count.first()
            }
        }

    @Test
    fun `ruler repository translates storage failures while preserving validation errors and cancellation`() =
        runTest {
            val failingSource = object : ToolkitTilesPreferencesDataSource by FakeToolkitTilesPreferencesDataSource() {
                override val rulerScale: Flow<Float> = flow { throw IOException("disk") }
                override val rulerSettings: Flow<RulerSettings> = flow {
                    throw CorruptionException("corrupt")
                }

                override suspend fun saveRulerScale(scale: Float) = throw IOException("disk")
                override suspend fun saveRulerSettings(settings: RulerSettings) = throw IOException("disk")
            }
            val failingRepository = DefaultRulerRepository(preferences = failingSource)

            assertEquals(
                StorageException.Reason.FAILED,
                assertFailsWith<StorageException> { failingRepository.scale.first() }.reason,
            )
            assertEquals(
                StorageException.Reason.CORRUPT,
                assertFailsWith<StorageException> { failingRepository.settings.first() }.reason,
            )
            assertFailsWith<StorageException> { failingRepository.saveScale(1f) }
            assertFailsWith<StorageException> { failingRepository.saveSettings(RulerSettings()) }

            val cancelledSource = object : ToolkitTilesPreferencesDataSource by FakeToolkitTilesPreferencesDataSource() {
                override val rulerScale: Flow<Float> = flow { throw CancellationException("cancelled") }
            }
            assertFailsWith<CancellationException> {
                DefaultRulerRepository(preferences = cancelledSource).scale.collect()
            }

            val validatingRepository = DefaultRulerRepository(
                preferences = DefaultToolkitTilesPreferencesDataSource(
                    dataStore = FakePreferencesDataStore(),
                ),
            )
            assertFailsWith<IllegalArgumentException> { validatingRepository.saveScale(Float.NaN) }
            assertFailsWith<IllegalArgumentException> {
                validatingRepository.saveSettings(RulerSettings(inchDivisions = 3))
            }
        }
}
