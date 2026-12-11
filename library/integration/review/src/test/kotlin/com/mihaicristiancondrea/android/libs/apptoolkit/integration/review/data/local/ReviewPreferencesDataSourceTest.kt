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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.data.local

import androidx.datastore.core.CorruptionException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.FakePreferencesDataStore
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ReviewPreferencesDataSourceTest {

    @Test
    fun `session count defaults to zero and increments`() = runTest {
        val dataStore = createDataStore()

        assertEquals(0, dataStore.sessionCount.first())

        dataStore.incrementSessionCount()
        dataStore.incrementSessionCount()

        assertEquals(2, dataStore.sessionCount.first())
    }

    @Test
    fun `has prompted review defaults to false and persists`() = runTest {
        val dataStore = createDataStore()

        assertFalse(dataStore.hasPromptedReview.first())

        dataStore.setHasPromptedReview(true)

        assertTrue(dataStore.hasPromptedReview.first())
    }

    @Test
    fun `read failures map to StorageException and recover once store succeeds`() = runTest {
        val store = FakePreferencesDataStore()
        val dataSource = DefaultReviewPreferencesDataSource(dataStore = store)

        store.readFailure = IOException("disk")
        val ioFailure = assertFailsWith<StorageException> { dataSource.sessionCount.first() }
        assertEquals(StorageException.Reason.FAILED, ioFailure.reason)

        store.readFailure = CorruptionException("corrupt")
        val corruptFailure = assertFailsWith<StorageException> {
            dataSource.hasPromptedReview.first()
        }
        assertEquals(StorageException.Reason.CORRUPT, corruptFailure.reason)

        store.readFailure = null
        assertEquals(0, dataSource.sessionCount.first())
        assertFalse(dataSource.hasPromptedReview.first())
    }

    @Test
    fun `read streams preserve cancellation and programming errors`() = runTest {
        val store = FakePreferencesDataStore()
        val dataSource = DefaultReviewPreferencesDataSource(dataStore = store)

        store.readFailure = CancellationException("cancelled")
        assertFailsWith<CancellationException> { dataSource.sessionCount.collect() }

        store.readFailure = IllegalStateException("bug")
        assertFailsWith<IllegalStateException> { dataSource.hasPromptedReview.first() }
    }

    private fun createDataStore(): DefaultReviewPreferencesDataSource =
        DefaultReviewPreferencesDataSource(dataStore = FakePreferencesDataStore())
}
