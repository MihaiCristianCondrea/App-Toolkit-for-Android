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

import android.net.Uri
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.local.DocumentLocalDataSource

/** Reads and writes documents through Android's content resolver. */
internal class DefaultDocumentRepository(
    private val source: DocumentLocalDataSource,
) : DocumentRepository {
    override suspend fun readText(uri: Uri, maxBytes: Int): String = source.readText(uri, maxBytes)

    override suspend fun writeText(uri: Uri, text: String) = source.writeText(uri, text)
}
