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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.validators

import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class PackageNameValidatorTest {

    @Test
    fun `accepts standard multi-segment package names`() {
        assertTrue("com.example.app".isValidPackageName())
        assertTrue("example.app".isValidPackageName())
        assertTrue("com.example_1.app2".isValidPackageName())
        assertTrue("com.Example.App_Name".isValidPackageName())
    }

    @Test
    fun `rejects blank, single-segment, and malformed package names`() {
        assertFalse("".isValidPackageName())
        assertFalse("   ".isValidPackageName())
        assertFalse("example".isValidPackageName())
        assertFalse(".com.example".isValidPackageName())
        assertFalse("com.example.".isValidPackageName())
        assertFalse("com..example".isValidPackageName())
        assertFalse("com.1example".isValidPackageName())
        assertFalse("com._example".isValidPackageName())
        assertFalse("com.my-app".isValidPackageName())
        assertFalse("com.example app".isValidPackageName())
    }
}
