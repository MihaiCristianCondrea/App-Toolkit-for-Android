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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.WeatherEffectsConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers.resolveAospShaderIncludes
import java.io.File
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AospRainShaderTest {

    @Test
    fun `hasRain reflects intensity`() {
        assertTrue(RainfallStyle(intensity = 1f).hasRain)
        assertTrue(RainfallStyle(intensity = 0.25f).hasRain)
        assertFalse(RainfallStyle(intensity = 0f).hasRain)
    }

    @Test
    fun `bundled AOSP rain_shower_layer asset resolves all includes cleanly`() {
        val assetsRoot = File("src/main/assets")
        val rawSource = File(assetsRoot, WeatherEffectsConstants.AOSP_RAIN_SHADER_ASSET_PATH).readText()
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
