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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.views

import android.graphics.RenderEffect
import android.os.Build
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.RainfallStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.RainfallViewEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.rainfall
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import androidx.compose.ui.graphics.luminance

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [28, 36], qualifiers = "w320dp-h640dp")
class RainfallOverlayRenderTest {
    private val duration = mutableFloatStateOf(1f)
    private val motion = object : MotionDurationScale {
        override val scaleFactor: Float
            get() = duration.floatValue
    }

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>(config = ComposeUiTestConfig(effectContext = motion))

    @Test
    fun `light phone rain follows motion preference and passes taps through`() {
        showRain(background = Color.White)

        compose.onNodeWithTag(SURFACE).performTouchInput { click(center) }
        compose.runOnIdle { assertEquals(1, taps) }

        assertTrue(hasRain(background = Color.White))

        setMotion(0f)
        assertFalse(hasRain(background = Color.White))

        setMotion(1f)
        assertTrue(hasRain(background = Color.White))
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp")
    fun `dark tablet rain renders on shader and Canvas paths`() {
        val background = Color(0xFF172033)
        showRain(background = background)

        assertTrue(hasRain(background = background))
    }

    @Test
    fun `view effect loads AOSP rain_shower_layer asset on API 33+ and clears when disabled`() {
        val appliedEffects = mutableListOf<RenderEffect?>()
        val enabledState = mutableStateOf(true)
        val targetView = object : View(compose.activity) {
            override fun isHardwareAccelerated(): Boolean = true

            override fun setRenderEffect(renderEffect: RenderEffect?) {
                appliedEffects += renderEffect
                super.setRenderEffect(renderEffect)
            }
        }.apply {
            layout(0, 0, 320, 640)
        }

        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF172033)).testTag(SURFACE)) {
                RainfallViewEffect(
                    targetView = targetView,
                    style = RainfallStyle(),
                    enabled = enabledState.value,
                )
            }
        }
        compose.mainClock.advanceTimeBy(80L)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            assertTrue(appliedEffects.isNotEmpty())
            assertNotNull(appliedEffects.last())
            assertFalse(hasRain(background = Color(0xFF172033)))

            setMotion(0f)
            compose.waitForIdle()
            assertNull(appliedEffects.last())

            setMotion(1f)
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(80L)
            assertNotNull(appliedEffects.last())

            compose.runOnIdle { enabledState.value = false }
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
            assertNull(appliedEffects.last())
        } else {
            assertTrue(appliedEffects.isEmpty())
        }
    }

    @Test
    fun `view overlay draws Canvas when shader is unavailable or fails`() {
        val background = Color(0xFF172033)
        val enabled = mutableStateOf(true)
        val targetView = object : View(compose.activity) {
            override fun isHardwareAccelerated(): Boolean = true

            override fun setRenderEffect(renderEffect: RenderEffect?) {
                if (renderEffect != null) throw IllegalStateException("Shader rejected")
            }
        }.apply {
            layout(0, 0, 320, 640)
        }

        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(modifier = Modifier.fillMaxSize().background(background).testTag(SURFACE)) {
                RainfallViewEffect(targetView = targetView, enabled = enabled.value)
            }
        }
        compose.mainClock.advanceTimeBy(160L)
        assertTrue(hasRain(background = background))

        setMotion(0f)
        assertFalse(hasRain(background = background))
        setMotion(1f)
        assertTrue(hasRain(background = background))

        compose.runOnIdle { enabled.value = false }
        compose.mainClock.advanceTimeBy(80L)
        assertFalse(hasRain(background = background))
    }

    @Test
    fun `Canvas fallback draws darker drops over a light surface`() {
        val darkSurface = mutableStateOf(true)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(modifier = Modifier.fillMaxSize().background(Color.White).testTag(SURFACE)) {
                RainfallViewEffect(targetView = null, darkSurface = darkSurface.value)
            }
        }
        compose.mainClock.advanceTimeBy(160L)
        val darkestForDarkSurface = darkestLuminance()

        compose.runOnIdle { darkSurface.value = false }
        compose.mainClock.advanceTimeBy(160L)

        assertTrue(darkestLuminance() < darkestForDarkSurface)
    }

    // API 28 has no RuntimeShader, so the public modifier draws the Canvas fallback, which
    // is the only path that colors by surface. On API 33+ the AGSL shader refracts the content.
    @Config(sdk = [28])
    @Test
    fun `the rainfall modifier draws darker drops when the surface turns light`() {
        val darkSurface = mutableStateOf(true)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .testTag(SURFACE)
                    .rainfall(darkSurface = darkSurface.value),
            )
        }
        compose.mainClock.advanceTimeBy(160L)
        val darkestForDarkSurface = darkestLuminance()

        compose.runOnIdle { darkSurface.value = false }
        compose.mainClock.advanceTimeBy(160L)

        assertTrue(darkestLuminance() < darkestForDarkSurface)
    }

    private var taps = 0

    private fun showRain(background: Color) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(SURFACE)
                    .rainfall(style = RainfallStyle()),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(color = background)
                        .clickable(interactionSource = null, indication = null) { taps++ },
                )
            }
        }
        compose.mainClock.advanceTimeBy(80L)
    }

    private fun setMotion(scale: Float) {
        compose.runOnIdle { duration.floatValue = scale }
        compose.mainClock.advanceTimeBy(80L)
    }

    private fun hasRain(background: Color): Boolean {
        val pixels = compose.onNodeWithTag(SURFACE).captureToImage().toPixelMap()
        val expected = background.toArgb()
        for (y in 0 until pixels.height) {
            for (x in 0 until pixels.width) {
                if (pixels[x, y].toArgb() != expected) return true
            }
        }
        return false
    }

    private fun darkestLuminance(): Float {
        val pixels = compose.onNodeWithTag(SURFACE).captureToImage().toPixelMap()
        var darkest = 1f
        for (y in 0 until pixels.height) {
            for (x in 0 until pixels.width) {
                darkest = minOf(darkest, pixels[x, y].luminance())
            }
        }
        return darkest
    }

    private companion object {
        const val SURFACE = "rain_surface"
    }
}
