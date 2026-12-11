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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.transformers

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class DisplayRatioTransformerTest {

    @Test
    fun `width and height give their ratio`() {
        assertEquals(9f / 16f, "9:16".toDisplayRatio())
        assertEquals(16f / 9f, "16:9".toDisplayRatio())
    }

    @Test
    fun `text without two positive numbers gives a portrait ratio`() {
        listOf("", "16", "a:b", "0:16", "9:-16").forEach { text ->
            assertEquals(9f / 16f, text.toDisplayRatio(), text)
        }
    }
}
