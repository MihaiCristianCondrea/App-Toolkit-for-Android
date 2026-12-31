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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories

import android.content.ContentResolver
import android.net.Uri
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.local.DocumentLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.testing.TestDispatchers
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DefaultDocumentRepositoryTest {
    private val resolver = mockk<ContentResolver>()
    private val document = mockk<Uri>()

    @Test
    fun `text is read back as it was written`() = runTest {
        val file = ByteArrayOutputStream()
        every { resolver.openOutputStream(document, "wt") } returns file

        repository().writeText(document, "Zażółć 🎉")
        holds(file.toByteArray())

        assertEquals("Zażółć 🎉", repository().readText(document))
    }

    @Test
    fun `the mark some Windows programs add is left out`() = runTest {
        holds("\uFEFF{}".encodeToByteArray())

        assertEquals("{}", repository().readText(document))
    }

    @Test
    fun `a document over the limit is not read`() = runTest {
        holds(ByteArray(11) { 'a'.code.toByte() })

        assertEquals(11, repository().readText(document, maxBytes = 11).length)
        holds(ByteArray(12) { 'a'.code.toByte() })
        assertFailsWith<IOException> { repository().readText(document, maxBytes = 11) }
    }

    @Test
    fun `a picture is not text`() = runTest {
        holds(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47))

        assertFailsWith<IOException> { repository().readText(document) }
    }

    @Test
    fun `a provider that fails is reported as an I O failure`() = runTest {
        every { resolver.openInputStream(document) } throws SecurityException("The permission ended")
        val failure = assertFailsWith<IOException> { repository().readText(document) }
        assertTrue(generateSequence<Throwable>(failure) { it.cause }.any { it is SecurityException })

        every { resolver.openInputStream(document) } returns null
        assertFailsWith<IOException> { repository().readText(document) }

        every { resolver.openOutputStream(document, "wt") } returns null
        assertFailsWith<IOException> { repository().writeText(document, "text") }
    }

    private fun holds(content: ByteArray) {
        every { resolver.openInputStream(document) } answers { ByteArrayInputStream(content) }
    }

    private fun TestScope.repository(): DocumentRepository = DefaultDocumentRepository(
        DocumentLocalDataSource(resolver, TestDispatchers(StandardTestDispatcher(testScheduler))),
    )
}
