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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.fallback

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class RainfallSimulationTest {

    private val phoneWidthPx = 1080
    private val phoneHeightPx = 2340
    private val pxPerDp = 2.625f

    @Test
    fun `drop count scales with density and is capped`() {
        val none = simulation(RainfallFallbackStyle(density = 0f))
        val light = simulation(RainfallFallbackStyle(density = 0.2f))
        val heavy = simulation(RainfallFallbackStyle(density = 0.8f))
        val capped = simulation(RainfallFallbackStyle(density = 1f, maxDrops = 25))

        assertEquals(0, none.dropCount)
        assertTrue(light.dropCount in 1 until heavy.dropCount)
        assertEquals(25, capped.dropCount)
    }

    @Test
    fun `the same physical screen gets the same amount of rain at any pixel density`() {
        val mdpi = RainfallSimulation(RainfallFallbackStyle(), Random(1)).apply {
            resize(widthPx = 400, heightPx = 800, pxPerDp = 1f)
        }
        val xxhdpi = RainfallSimulation(RainfallFallbackStyle(), Random(1)).apply {
            resize(widthPx = 1200, heightPx = 2400, pxPerDp = 3f)
        }

        assertEquals(mdpi.dropCount, xxhdpi.dropCount)
    }

    @Test
    fun `drops fall, stay on the surface sideways, and come back above it`() {
        val simulation = simulation(RainfallFallbackStyle(density = 0.5f, wind = 1f))
        val before = (0 until simulation.dropCount).map { simulation.positionOf(it).y }

        simulation.advance(elapsedMillis = 16f)

        (0 until simulation.dropCount).forEach { index ->
            val position = simulation.positionOf(index)
            assertTrue(position.y > before[index] || position.y < 0f)
            assertTrue(position.x in 0f..phoneWidthPx.toFloat())
        }
    }

    @Test
    fun `glass drops share the cap and slide more slowly than airborne rain`() {
        val rain = simulation(RainfallFallbackStyle(density = 1f, maxDrops = 32, gusts = 0f))
        var airborne = 0
        var glass = 0
        rain.forEachStreak { _, _, _, _, _, _, _ -> airborne++ }
        rain.forEachGlassDrop { _, _, _, _, _, _ -> glass++ }
        assertEquals(30, airborne)
        assertEquals(2, glass)

        val beforeStreak = rain.positionOf(index = 0).y
        val beforeBead = rain.positionOf(index = 31).y
        rain.advance(elapsedMillis = 16f)

        val streakTravel = rain.positionOf(index = 0).y - beforeStreak
        val beadTravel = rain.positionOf(index = 31).y - beforeBead
        assertTrue(beadTravel > 0f && beadTravel < streakTravel)
    }

    @Test
    fun `landing drops splash, unless splashes are off`() {
        val splashing = simulation(RainfallFallbackStyle(density = 0.5f))
        val dry = simulation(RainfallFallbackStyle(density = 0.5f, splashes = false))

        repeat(times = 120) {
            splashing.advance(elapsedMillis = 16f)
            dry.advance(elapsedMillis = 16f)
        }

        assertTrue(splashing.splashCount > 0)
        assertEquals(0, dry.splashCount)
    }

    @Test
    fun `gusts swing the wind and steady wind stays put`() {
        val gusty = simulation(RainfallFallbackStyle(gusts = 1f))
        val steady = simulation(RainfallFallbackStyle(gusts = 0f))
        val gustySlants = mutableSetOf<Float>()
        val steadySlants = mutableSetOf<Float>()

        repeat(times = 200) {
            gusty.advance(elapsedMillis = 50f)
            steady.advance(elapsedMillis = 50f)
            gustySlants += gusty.windSlant
            steadySlants += steady.windSlant
        }

        assertTrue(gustySlants.max() - gustySlants.min() > 0.2f)
        assertEquals(1, steadySlants.size)
    }

    @Test
    fun `showers thin the rain and steady rain keeps every drop`() {
        val showery = simulation(RainfallFallbackStyle(showers = 1f))
        val steady = simulation(RainfallFallbackStyle(showers = 0f))
        var thinnest = 1f

        repeat(times = 600) {
            showery.advance(elapsedMillis = 50f)
            steady.advance(elapsedMillis = 50f)
            thinnest = minOf(thinnest, showery.intensity)
            assertEquals(1f, steady.intensity)
        }

        assertTrue(thinnest < 0.5f)
        assertFalse(showery.intensity > 1f)
    }

    /** Without drops only the waves move, for two hours of 50 ms frames. */
    @Test
    fun `the wind stays smooth however long the rain falls`() {
        val rain = simulation(RainfallFallbackStyle(density = 0f, gusts = 1f))
        var previous = rain.windSlant
        var largestStep = 0f

        repeat(times = 144_000) {
            rain.advance(elapsedMillis = 50f)
            largestStep = maxOf(largestStep, kotlin.math.abs(rain.windSlant - previous))
            previous = rain.windSlant
        }

        assertTrue(largestStep < 0.05f, "the wind jumped by $largestStep in one frame")
    }

    @Test
    fun `resizing at the same pixel dimensions responds to a new density`() {
        val rain = simulation(RainfallFallbackStyle())
        val original = rain.dropCount

        rain.resize(widthPx = phoneWidthPx, heightPx = phoneHeightPx, pxPerDp = pxPerDp * 2f)

        assertTrue(rain.dropCount in 1 until original)
    }

    @Test
    fun `narrow surfaces wrap quickly moving drops through repeated edge crossings`() {
        val rain = RainfallSimulation(
            style = RainfallFallbackStyle(density = 1f, speed = 80f, wind = 1f, gusts = 0f),
            random = Random(4),
        )
        rain.resize(widthPx = 20, heightPx = 1400, pxPerDp = 1f)
        assertTrue(rain.dropCount > 0)

        repeat(40) {
            rain.advance(elapsedMillis = 50f)
            for (index in 0 until rain.dropCount) {
                assertTrue(rain.positionOf(index).x in 0f..20f)
            }
        }
    }

    @Test
    fun `nonfinite frame intervals leave the drop state intact`() {
        val rain = simulation(RainfallFallbackStyle())
        val first = rain.positionOf(index = 0)

        rain.advance(elapsedMillis = Float.NaN)
        rain.advance(elapsedMillis = Float.POSITIVE_INFINITY)

        assertEquals(first, rain.positionOf(index = 0))
    }

    private fun simulation(style: RainfallFallbackStyle) = RainfallSimulation(style, Random(7)).apply {
        resize(widthPx = phoneWidthPx, heightPx = phoneHeightPx, pxPerDp = pxPerDp)
    }
}
