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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local

import androidx.datastore.core.CorruptionException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import kotlin.test.assertFailsWith

class StorageCallsTest {

    @Test
    fun `storageCall translates IOException and CorruptionException`() = runTest {
        val ioCause = IOException("disk error")
        val ioFailure = assertFailsWith<StorageException> { storageCall<Unit> { throw ioCause } }
        assertEquals(StorageException.Reason.FAILED, ioFailure.reason)
        assertSame(ioCause, ioFailure.cause)

        val corruptCause = CorruptionException("corrupt bytes")
        val corruptFailure = assertFailsWith<StorageException> {
            storageCall<Unit> { throw corruptCause }
        }
        assertEquals(StorageException.Reason.CORRUPT, corruptFailure.reason)
        assertSame(corruptCause, corruptFailure.cause)
    }

    @Test
    fun `storageCall preserves existing StorageException cancellation and programming errors`() = runTest {
        val existing = StorageException(reason = StorageException.Reason.FULL)
        val rethrownExisting = assertFailsWith<StorageException> {
            storageCall<Unit> { throw existing }
        }
        assertSame(existing, rethrownExisting)

        val cancellation = CancellationException("cancelled")
        val rethrownCancellation = assertFailsWith<CancellationException> {
            storageCall<Unit> { throw cancellation }
        }
        assertSame(cancellation, rethrownCancellation)

        val bug = IllegalStateException("programming error")
        val rethrownBug = assertFailsWith<IllegalStateException> {
            storageCall<Unit> { throw bug }
        }
        assertSame(bug, rethrownBug)
    }

    @Test
    fun `asStorageFlow translates upstream storage failures and preserves cause`() = runTest {
        val ioCause = IOException("disk read failed")
        val ioFailure = assertFailsWith<StorageException> {
            flow<Int> { throw ioCause }.asStorageFlow().first()
        }
        assertEquals(StorageException.Reason.FAILED, ioFailure.reason)
        assertSame(ioCause, ioFailure.cause)

        val corruptCause = CorruptionException("bad protobuf")
        val corruptFailure = assertFailsWith<StorageException> {
            flow<Int> { throw corruptCause }.asStorageFlow().first()
        }
        assertEquals(StorageException.Reason.CORRUPT, corruptFailure.reason)
        assertSame(corruptCause, corruptFailure.cause)
    }

    @Test
    fun `asStorageFlow preserves existing StorageException cancellation and programming errors`() = runTest {
        val existing = StorageException(reason = StorageException.Reason.BUSY)
        val rethrownExisting = assertFailsWith<StorageException> {
            flow<Int> { throw existing }.asStorageFlow().first()
        }
        assertSame(existing, rethrownExisting)

        val cancellation = CancellationException("cancelled")
        val rethrownCancellation = assertFailsWith<CancellationException> {
            flow<Int> { throw cancellation }.asStorageFlow().collect()
        }
        assertSame(cancellation, rethrownCancellation)

        val bug = IllegalArgumentException("invalid argument")
        val rethrownBug = assertFailsWith<IllegalArgumentException> {
            flow<Int> { throw bug }.asStorageFlow().first()
        }
        assertSame(bug, rethrownBug)
    }

    @Test
    fun `asStorageFlow applied before business mapping does not wrap downstream errors`() = runTest {
        val downstreamError = IOException("downstream transform I/O")

        val thrown = assertFailsWith<IOException> {
            flowOf(1)
                .asStorageFlow()
                .map { throw downstreamError }
                .first()
        }

        assertSame(downstreamError, thrown)
    }
}
