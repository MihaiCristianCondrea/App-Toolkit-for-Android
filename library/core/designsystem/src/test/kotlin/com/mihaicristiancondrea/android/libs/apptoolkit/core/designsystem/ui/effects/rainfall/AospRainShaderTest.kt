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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall

import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.advanceAospWeatherTimeSeconds
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.computeAospWeatherAspectRatio
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.computeAospWeatherGridScale
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.resolveAospShaderIncludes
import java.io.File
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AospRainShaderTest {

    @Test
    fun `grid scale matches AOSP compact, medium, and expanded breakpoints`() {
        val defaultWidthDp = 1080f / 2.625f

        val compact = computeAospWeatherGridScale(widthPx = 1080f, density = 2.625f)
        assertEquals(1f, compact, 1e-5f)

        val medium = computeAospWeatherGridScale(widthPx = 1400f, density = 2f)
        assertEquals((0.9f * 700f) / defaultWidthDp, medium, 1e-5f)

        val expanded = computeAospWeatherGridScale(widthPx = 1800f, density = 2f)
        assertEquals((0.8f * 900f) / defaultWidthDp, expanded, 1e-5f)
    }

    @Test
    fun `grid scale falls back safely for empty dimensions or invalid density`() {
        assertEquals(1f, computeAospWeatherGridScale(widthPx = 0f, density = 2f), 1e-5f)
        assertEquals(1f, computeAospWeatherGridScale(widthPx = 1080f, density = 0f), 1e-5f)
    }

    @Test
    fun `aspect ratio matches AOSP GraphicsUtils getAspectRatio`() {
        assertEquals(0.5f, computeAospWeatherAspectRatio(widthPx = 540f, heightPx = 1080f), 1e-5f)
        assertEquals(-1f, computeAospWeatherAspectRatio(widthPx = 0f, heightPx = 1080f), 1e-5f)
        assertEquals(-1f, computeAospWeatherAspectRatio(widthPx = 540f, heightPx = 0f), 1e-5f)
    }

    @Test
    fun `time advancement scales with speed and clamps background frame gaps`() {
        val normalStep = advanceAospWeatherTimeSeconds(
            currentSeconds = 1.0f,
            deltaNanos = 16_000_000L,
            speed = 1f,
        )
        assertEquals(1.016f, normalStep, 1e-5f)

        val clampedStep = advanceAospWeatherTimeSeconds(
            currentSeconds = 2.0f,
            deltaNanos = 5_000_000_000L,
            speed = 1.5f,
        )
        assertEquals(2.15f, clampedStep, 1e-5f)

        assertEquals(
            2.0f,
            advanceAospWeatherTimeSeconds(currentSeconds = 2.0f, deltaNanos = 0L, speed = 1f),
            1e-5f,
        )
        assertEquals(
            2.0f,
            advanceAospWeatherTimeSeconds(currentSeconds = 2.0f, deltaNanos = 16_000_000L, speed = 0f),
            1e-5f,
        )
    }

    @Test
    fun `hasRain reflects intensity`() {
        assertTrue(RainfallStyle(intensity = 1f).hasRain())
        assertTrue(RainfallStyle(intensity = 0.25f).hasRain())
        assertFalse(RainfallStyle(intensity = 0f).hasRain())
    }

    @Test
    fun `bundled AOSP rain_shower_layer asset resolves all includes cleanly`() {
        val assetsRoot = File("src/main/assets")
        val rawSource = File(assetsRoot, AOSP_RAIN_SHADER_ASSET_PATH).readText()
        val resolved = resolveAospShaderIncludes(source = rawSource) { includePath ->
            File(assetsRoot, includePath).readText()
        }

        assertFalse(resolved.contains("#include"))
        assertTrue(resolved.contains("uniform shader background;"))
        assertTrue(resolved.contains("Rain generateRain("))
        assertTrue(resolved.contains("GlassRain generateGlassRain("))
        assertTrue(resolved.contains("vec3 generateStaticGlassRain("))
        assertTrue(resolved.contains("float drawSplash("))
        assertTrue(resolved.contains("const vec3 highlightColor = vec3(0.9, 1., 1.);"))
    }
}
