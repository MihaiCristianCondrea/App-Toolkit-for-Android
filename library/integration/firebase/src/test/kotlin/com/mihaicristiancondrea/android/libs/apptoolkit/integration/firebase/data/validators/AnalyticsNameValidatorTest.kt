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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.validators

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AnalyticsNameValidatorTest {

    @Test
    fun `event names start with a letter and run to 40 characters`() {
        assertTrue(isValidEventName(name = "select_content"))
        assertTrue(isValidEventName(name = "a" + "b".repeat(39)))
        assertFalse(isValidEventName(name = "a" + "b".repeat(40)))
        assertFalse(isValidEventName(name = "1st_open"))
        assertFalse(isValidEventName(name = "_private"))
        assertFalse(isValidEventName(name = "screen-view"))
        assertFalse(isValidEventName(name = ""))
    }

    @Test
    fun `event and parameter names reject Google's reserved prefixes`() {
        listOf("firebase_open", "google_ad", "ga_session").forEach { name ->
            assertFalse(isValidEventName(name = name), name)
            assertFalse(isValidParamName(name = name), name)
        }
        assertTrue(isValidParamName(name = "content_type"))
    }

    @Test
    fun `user property names run to 24 characters and reject reserved prefixes`() {
        assertTrue(isValidUserPropertyName(name = "theme_mode"))
        assertTrue(isValidUserPropertyName(name = "a" + "b".repeat(23)))
        assertFalse(isValidUserPropertyName(name = "a" + "b".repeat(24)))
        assertFalse(isValidUserPropertyName(name = "firebase_user"))
        assertFalse(isValidUserPropertyName(name = "9lives"))
    }
}
