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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.formatters

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "tr-rTR")
class PercentFormatterTest {
    @get:Rule
    val compose = createComposeRule()

    private val processLocale: Locale = Locale.getDefault()

    @After
    fun tearDown() {
        Locale.setDefault(processLocale)
    }

    @Test
    fun `percentages keep the language of the screen when the process has another`() {
        val texts = mutableListOf<String>()
        Locale.setDefault(Locale.US)

        compose.setContent {
            texts += formatPercent(percent = 42)
            texts += formatShare(share = 0.42f)
        }
        compose.waitForIdle()

        assertEquals(listOf("%42", "%42"), texts)
    }
}
