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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.DynamicPaletteVariant
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertAll

class DynamicPaletteVariantTransformerTest {

    @Test
    fun `clampDynamicPaletteVariant keeps supported indices and clamps out-of-range values`() {
        assertAll(
            { assertEquals(DynamicPaletteVariant.MIN, clampDynamicPaletteVariant(variant = -1)) },
            { assertEquals(DynamicPaletteVariant.MIN, clampDynamicPaletteVariant(variant = Int.MIN_VALUE)) },
            {
                DynamicPaletteVariant.indices.forEach { index ->
                    assertEquals(index, clampDynamicPaletteVariant(variant = index))
                }
            },
            { assertEquals(DynamicPaletteVariant.MAX, clampDynamicPaletteVariant(variant = DynamicPaletteVariant.MAX + 1)) },
            { assertEquals(DynamicPaletteVariant.MAX, clampDynamicPaletteVariant(variant = Int.MAX_VALUE)) },
        )
    }
}
