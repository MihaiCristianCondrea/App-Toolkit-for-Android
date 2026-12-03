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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class WeatherRenderPathTest {
    @Test
    fun `API 32 always uses Canvas`() {
        assertEquals(WeatherRenderPath.Canvas, weatherRenderPath(32, true, true))
    }

    @Test
    fun `API 33 and newer with working hardware shader use only the shader`() {
        for (api in listOf(33, 34, 36)) {
            assertEquals(WeatherRenderPath.Shader, weatherRenderPath(api, true, true))
        }
    }

    @Test
    fun `shader failure selects Canvas even on newer Android`() {
        assertEquals(WeatherRenderPath.Canvas, weatherRenderPath(36, true, false))
    }

    @Test
    fun `software rendering selects Canvas`() {
        assertEquals(WeatherRenderPath.Canvas, weatherRenderPath(36, false, true))
    }
}
