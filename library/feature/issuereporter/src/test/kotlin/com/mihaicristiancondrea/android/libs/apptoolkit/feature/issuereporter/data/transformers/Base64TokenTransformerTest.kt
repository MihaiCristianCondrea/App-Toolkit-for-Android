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

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class Base64TokenTransformerTest {

    @Test
    fun `decodeBase64Token decodes valid base64 and returns empty on invalid input`() {
        assertAll(
            { assertEquals("github-token", decodeBase64Token(encodedToken = "Z2l0aHViLXRva2Vu")) },
            { assertEquals("", decodeBase64Token(encodedToken = "")) },
            { assertEquals("", decodeBase64Token(encodedToken = "not-base64%%%")) },
        )
    }
}
