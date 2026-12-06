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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall

import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.WeatherEffectsConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers.resolveAospShaderIncludes
import java.io.File
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AospSnowShaderTest {

    @Test
    fun `grid size matches AOSP SnowEffect 7x2 scaling across breakpoints`() {
        val (compactColumns, compactRows) = computeAospSnowGridSize(widthPx = 1080f, density = 2.625f)
        assertEquals(7f, compactColumns, 1e-5f)
        assertEquals(2f, compactRows, 1e-5f)

        val defaultWidthDp = 1080f / 2.625f
        val expectedExpandedScale = (0.8f * 900f) / defaultWidthDp
        val (expandedColumns, expandedRows) = computeAospSnowGridSize(widthPx = 1800f, density = 2f)
        assertEquals(7f * expectedExpandedScale, expandedColumns, 1e-5f)
        assertEquals(2f * expectedExpandedScale, expandedRows, 1e-5f)
    }

    @Test
    fun `hasSnow and effectiveSpeed reflect style parameters`() {
        assertTrue(SnowfallStyle(intensity = 1f).hasSnow)
        assertTrue(SnowfallStyle(intensity = 0.2f).hasSnow)
        assertFalse(SnowfallStyle(intensity = 0f).hasSnow)

        assertEquals(WeatherEffectsConstants.AOSP_SNOW_BASE_SPEED, SnowfallStyle().effectiveSpeed, 1e-5f)
        assertEquals(
            WeatherEffectsConstants.AOSP_SNOW_BASE_SPEED * 1.5f,
            SnowfallStyle(speed = 1.5f).effectiveSpeed,
            1e-5f,
        )
    }

    @Test
    fun `bundled AOSP snow_effect and snow_flake_samples assets resolve all includes cleanly`() {
        val assetsRoot = File("src/main/assets")

        val rawSnow = File(assetsRoot, WeatherEffectsConstants.AOSP_SNOW_SHADER_ASSET_PATH).readText()
        val resolvedSnow = resolveAospShaderIncludes(source = rawSnow) { includePath ->
            File(assetsRoot, includePath).readText()
        }
        assertFalse(resolvedSnow.contains("#include"))
        assertTrue(resolvedSnow.contains("uniform shader background;"))
        assertTrue(resolvedSnow.contains("uniform shader snowFlakeSamples;"))
        assertTrue(resolvedSnow.contains("Snow generateSnow("))
        assertTrue(resolvedSnow.contains("const vec4 snowColor = vec4(1., 1., 1., 0.95);"))

        val rawSamples = File(
            assetsRoot,
            WeatherEffectsConstants.AOSP_SNOW_FLAKE_SAMPLES_SHADER_ASSET_PATH,
        ).readText()
        val resolvedSamples = resolveAospShaderIncludes(source = rawSamples) { includePath ->
            File(assetsRoot, includePath).readText()
        }
        assertFalse(resolvedSamples.contains("#include"))
        assertTrue(resolvedSamples.contains("uniform float2 canvasSize;"))
        assertTrue(resolvedSamples.contains("uniform float snowFlakeSamplesSize;"))
        assertTrue(resolvedSamples.contains("highp float idGenerator("))
    }
}
