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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers

import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.window.AppWindowWidthSizeClass
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class WindowSizeClassMappersTest {

    @Test
    fun `Dp maps every V2 width breakpoint boundary accurately`() {
        assertEquals(AppWindowWidthSizeClass.Compact, 0.dp.toAppWindowWidthSizeClass())
        assertEquals(AppWindowWidthSizeClass.Compact, 599.dp.toAppWindowWidthSizeClass())
        assertEquals(AppWindowWidthSizeClass.Medium, 600.dp.toAppWindowWidthSizeClass())
        assertEquals(AppWindowWidthSizeClass.Medium, 839.dp.toAppWindowWidthSizeClass())
        assertEquals(AppWindowWidthSizeClass.Expanded, 840.dp.toAppWindowWidthSizeClass())
        assertEquals(AppWindowWidthSizeClass.Expanded, 1199.dp.toAppWindowWidthSizeClass())
        assertEquals(AppWindowWidthSizeClass.Large, 1200.dp.toAppWindowWidthSizeClass())
        assertEquals(AppWindowWidthSizeClass.Large, 1599.dp.toAppWindowWidthSizeClass())
        assertEquals(AppWindowWidthSizeClass.ExtraLarge, 1600.dp.toAppWindowWidthSizeClass())
    }

    @Test
    fun `WindowSizeClass and Dp mappers agree across every width bucket`() {
        val widths = listOf(360, 599, 600, 839, 840, 1199, 1200, 1599, 1600, 1920)
        widths.forEach { width ->
            val sizeClass = WindowSizeClass.BREAKPOINTS_V2.computeWindowSizeClass(
                widthDp = width.toFloat(),
                heightDp = 800f,
            )
            assertEquals(
                expected = width.dp.toAppWindowWidthSizeClass(),
                actual = sizeClass.toAppWindowWidthSizeClass(),
                message = "Mismatch at ${width}dp",
            )
        }
    }
}
