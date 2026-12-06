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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local

import androidx.datastore.core.CorruptionException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingPreferencesDataSourceTest {

    @Test
    fun `startup defaults to true and persists explicit false`() = runTest {
        val dataStore = createDataStore()

        assertTrue(dataStore.startup.first())

        dataStore.saveStartup(isFirstTime = false)

        assertFalse(dataStore.startup.first())
    }

    @Test
    fun `startup translates storage read failures into StorageException`() = runTest {
        val store = FakePreferencesDataStore()
        val dataSource = DefaultOnboardingPreferencesDataSource(dataStore = store)

        store.readFailure = IOException("disk")
        val ioFailure = assertFailsWith<StorageException> { dataSource.startup.first() }
        assertEquals(StorageException.Reason.FAILED, ioFailure.reason)

        store.readFailure = CorruptionException("corrupt")
        val corruptFailure = assertFailsWith<StorageException> { dataSource.startup.first() }
        assertEquals(StorageException.Reason.CORRUPT, corruptFailure.reason)

        store.readFailure = null
        assertTrue(dataSource.startup.first())
    }

    @Test
    fun `startup passes through cancellation and programming errors`() = runTest {
        val store = FakePreferencesDataStore()
        val dataSource = DefaultOnboardingPreferencesDataSource(dataStore = store)

        store.readFailure = CancellationException("cancelled")
        assertFailsWith<CancellationException> { dataSource.startup.collect() }

        store.readFailure = IllegalStateException("bug")
        assertFailsWith<IllegalStateException> { dataSource.startup.first() }
    }

    private fun createDataStore(): DefaultOnboardingPreferencesDataSource =
        DefaultOnboardingPreferencesDataSource(dataStore = FakePreferencesDataStore())
}
