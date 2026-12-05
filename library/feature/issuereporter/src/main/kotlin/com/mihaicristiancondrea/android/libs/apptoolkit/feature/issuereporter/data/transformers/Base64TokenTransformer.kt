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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.issuereporter.data.transformers

import kotlin.io.encoding.Base64

/**
 * Decodes a Base64-encoded token into UTF-8 text, returning an empty string on malformed input.
 *
 * @param encodedToken Base64-encoded token string supplied by the host configuration.
 * @return Decoded UTF-8 token text, or an empty string if decoding fails.
 */
fun decodeBase64Token(encodedToken: String): String =
    runCatching { String(bytes = Base64.decode(source = encodedToken), charset = Charsets.UTF_8) }
        .getOrDefault(defaultValue = "")
