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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.local

import android.content.ContentResolver
import android.net.Uri
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.constants.DocumentConstants
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream

/** Reads and writes documents through the app that provides them, on the IO dispatcher. */
internal class DocumentLocalDataSource(
    private val resolver: ContentResolver,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun readText(uri: Uri, maxBytes: Int): String = access {
        val input = resolver.openInputStream(uri) ?: throw IOException("The document cannot be read")
        input.use { it.readAtMost(maxBytes) }
            .decodeToString(throwOnInvalidSequence = true)
            .removePrefix(DocumentConstants.BYTE_ORDER_MARK)
    }

    suspend fun writeText(uri: Uri, text: String): Unit = access {
        val output = resolver.openOutputStream(uri, DocumentConstants.REPLACE_MODE)
            ?: throw IOException("The document cannot be written")
        output.use { it.write(text.encodeToByteArray()) }
    }

    /**
     * Any app can provide a document, and whatever it throws arrives here, such as a
     * [SecurityException] once the permission for the document has ended.
     */
    private suspend fun <T> access(block: () -> T): T = withContext(dispatchers.io) {
        try {
            block()
        } catch (failure: RuntimeException) {
            throw IOException("The document's provider failed", failure)
        }
    }
}

private fun InputStream.readAtMost(maxBytes: Int): ByteArray {
    val content = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    while (true) {
        val count = read(buffer)
        if (count < 0) return content.toByteArray()
        if (count > maxBytes - content.size()) throw IOException("The document is larger than $maxBytes bytes")
        content.write(buffer, 0, count)
    }
}
