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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.transformers

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.StaticPaletteIds
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll
import org.junit.jupiter.api.assertThrows

class StaticPaletteTransformerTest {

    @Test
    fun `sanitizeStaticPaletteId preserves supported ids and falls back to default`() {
        assertAll(
            {
                StaticPaletteIds.withDefault.forEach { paletteId ->
                    assertEquals(paletteId, sanitizeStaticPaletteId(id = paletteId))
                }
            },
            { assertEquals(StaticPaletteIds.DEFAULT, sanitizeStaticPaletteId(id = "")) },
            { assertEquals(StaticPaletteIds.DEFAULT, sanitizeStaticPaletteId(id = "unknown")) },
            { assertEquals(StaticPaletteIds.DEFAULT, sanitizeStaticPaletteId(id = "BLUE")) },
        )
    }

    @Test
    fun `supported ids keep their persisted values and display order`() {
        assertEquals(
            listOf(
                "default", "monochrome", "blue", "purple", "android", "green", "red", "orange",
                "yellow", "rose", "christmas", "halloween", "skin",
            ),
            StaticPaletteIds.withDefault,
        )
    }

    @Test
    fun `supported ids cannot be changed through a mutable cast`() {
        @Suppress("UNCHECKED_CAST")
        val mutable = StaticPaletteIds.withDefault as MutableList<String>

        assertThrows<UnsupportedOperationException> { mutable[1] = "unknown" }
        assertEquals(StaticPaletteIds.DEFAULT, sanitizeStaticPaletteId(id = "unknown"))
    }
}
