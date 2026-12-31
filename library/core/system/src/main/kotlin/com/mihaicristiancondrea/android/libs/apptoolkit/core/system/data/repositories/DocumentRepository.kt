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
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.constants.DocumentConstants
import java.io.IOException

/**
 * Reads and writes the text files a person picks, for exports, imports and backups. The addresses
 * come from `rememberDocumentExport` and `rememberDocumentImport` in `:library:core:ui`.
 */
interface DocumentRepository {

    /**
     * Reads a document as UTF-8 text.
     *
     * @throws IOException when the document cannot be read, is larger than [maxBytes] or is not text.
     */
    suspend fun readText(uri: Uri, maxBytes: Int = DocumentConstants.MAX_TEXT_BYTES): String

    /**
     * Replaces everything in a document with [text].
     *
     * @throws IOException when the document cannot be written.
     */
    suspend fun writeText(uri: Uri, text: String)
}
