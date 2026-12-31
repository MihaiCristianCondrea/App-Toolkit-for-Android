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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.fallback

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class SnowfallSimulationTest {

    private val phoneWidthPx = 1080
    private val phoneHeightPx = 2340
    private val pxPerDp = 2.625f

    @Test
    fun `flake count scales with density and is capped`() {
        val none = simulation(SnowfallFallbackStyle(density = 0f))
        val light = simulation(SnowfallFallbackStyle(density = 0.2f))
        val heavy = simulation(SnowfallFallbackStyle(density = 0.8f))
        val capped = simulation(SnowfallFallbackStyle(density = 1f, maxFlakes = 25))

        assertEquals(0, none.flakeCount)
        assertTrue(light.flakeCount in 1 until heavy.flakeCount)
        assertEquals(25, capped.flakeCount)
    }

    @Test
    fun `the same physical screen gets the same amount of snow at any pixel density`() {
        val mdpi = SnowfallSimulation(SnowfallFallbackStyle(), Random(1)).apply {
            resize(widthPx = 400, heightPx = 800, pxPerDp = 1f)
        }
        val xxhdpi = SnowfallSimulation(SnowfallFallbackStyle(), Random(1)).apply {
            resize(widthPx = 1200, heightPx = 2400, pxPerDp = 3f)
        }

        assertEquals(mdpi.flakeCount, xxhdpi.flakeCount)
    }

    /** The simulation runs long enough for every flake to cross the whole screen at least once. */
    @Test
    fun `flakes fall and re-enter from the top once past the bottom`() {
        val simulation = simulation(SnowfallFallbackStyle(density = 0.5f))
        val before = (0 until simulation.flakeCount).map { simulation.positionOf(it).y }

        simulation.advance(elapsedMillis = 16f)
        val after = (0 until simulation.flakeCount).map { simulation.positionOf(it).y }
        assertTrue(before.indices.all { after[it] > before[it] }, "every flake moves down")

        repeat(3_000) { simulation.advance(elapsedMillis = 16f) }
        (0 until simulation.flakeCount).forEach { index ->
            val position = simulation.positionOf(index)
            val radius = simulation.radiusOf(index)
            assertTrue(position.y in -radius..phoneHeightPx + radius, "flake $index left the screen")
        }
    }

    @Test
    fun `a late frame moves the snow by one bounded step`() {
        val slow = simulation(SnowfallFallbackStyle())
        val late = simulation(SnowfallFallbackStyle())

        slow.advance(elapsedMillis = 50f)
        late.advance(elapsedMillis = 5_000f)

        (0 until slow.flakeCount).forEach { index ->
            assertEquals(slow.positionOf(index).y, late.positionOf(index).y, 0.001f)
        }
    }

    @Test
    fun `wind pushes flakes sideways but keeps them on screen`() {
        val simulation = simulation(SnowfallFallbackStyle(wind = 1f, density = 0.5f))

        repeat(3_000) { simulation.advance(elapsedMillis = 16f) }

        (0 until simulation.flakeCount).forEach { index ->
            val x = simulation.positionOf(index).x
            assertTrue(x in -200f..phoneWidthPx + 200f, "flake $index drifted away to $x")
        }
    }

    @Test
    fun `resizing at the same pixel dimensions responds to a new density`() {
        val snow = simulation(SnowfallFallbackStyle())
        val original = snow.flakeCount

        snow.resize(widthPx = phoneWidthPx, heightPx = phoneHeightPx, pxPerDp = pxPerDp * 2f)

        assertTrue(snow.flakeCount in 1 until original)
    }

    @Test
    fun `nonfinite frame intervals leave the flake state intact`() {
        val snow = simulation(SnowfallFallbackStyle())
        val before = snow.positionOf(index = 0)

        snow.advance(elapsedMillis = Float.NaN)
        snow.advance(elapsedMillis = Float.POSITIVE_INFINITY)

        assertEquals(before, snow.positionOf(index = 0))
    }

    private fun simulation(style: SnowfallFallbackStyle): SnowfallSimulation =
        SnowfallSimulation(style = style, random = Random(seed = 42)).apply {
            resize(widthPx = phoneWidthPx, heightPx = phoneHeightPx, pxPerDp = pxPerDp)
        }
}
