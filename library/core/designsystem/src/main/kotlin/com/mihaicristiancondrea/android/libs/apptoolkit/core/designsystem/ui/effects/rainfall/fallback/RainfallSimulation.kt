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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.ParticleSimulation
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Simulates drops from far to near, each with a depth-dependent size, speed and wind response.
 * Primitive arrays hold the active drops and a fixed pool of impacts. All positions are pixels.
 */
internal class RainfallSimulation(
    private val style: RainfallFallbackStyle,
    private val random: Random = Random.Default,
) : ParticleSimulation {
    private var width: Float = 0f
    private var height: Float = 0f
    private var pxPerDp: Float = 1f

    private var x = FloatArray(0)
    private var y = FloatArray(0)
    private var length = FloatArray(0)
    private var thickness = FloatArray(0)
    private var localSlant = FloatArray(0)
    private var windResponse = FloatArray(0)

    /** Pixels per millisecond, straight down. */
    private var fallSpeed = FloatArray(0)

    /** How far down the surface the drop lands; below the surface, it falls out of sight. */
    private var landingY = FloatArray(0)

    /** How wide the drop's splash grows, in pixels. */
    private var splashRadius = FloatArray(0)

    /** Whether the drop is seen on this fall; see [intensity]. */
    private var visible = BooleanArray(0)

    private var paletteIndex = IntArray(0)

    /** Packed color with the drop's opacity applied. */
    private var color = IntArray(0)

    private var splashX = FloatArray(0)
    private var splashY = FloatArray(0)
    private var splashMaxRadius = FloatArray(0)

    /** Milliseconds since the splash started, or below zero while its slot is free. */
    private var splashAge = FloatArray(0)
    private var splashColor = IntArray(0)
    private var nextSplash: Int = 0
    private var glassStart: Int = 0
    private val renderer by lazy(LazyThreadSafetyMode.NONE) { RainfallRenderer(style = style) }

    /**
     * Where each of the gusts' and the showers' two waves is in its cycle, as a share of a turn.
     * Each wraps at its own full cycle, so the waves stay smooth however long the rain falls.
     */
    private val gustPhases = FloatArray(2)
    private val showerPhases = FloatArray(2)

    /** The prevailing sideways drift per pixel fallen, before local wind and inertia. */
    var windSlant: Float = baseSlant() + style.gusts * MAX_GUST_SLANT * wave(gustPhases)
        private set

    /** The share of drops that fall visibly right now, from `1 - showers` to `1`. */
    var intensity: Float = 1f
        private set

    val dropCount: Int
        get() = y.size

    override val particleCount: Int
        get() = dropCount

    /** Number of splashes currently spreading. */
    val splashCount: Int
        get() = splashAge.count { it >= 0f }

    /** The head of drop [index], the end nearest the ground. */
    fun positionOf(index: Int): Offset = Offset(x[index], y[index])

    /**
     * Rebuilds the drops for a [widthPx] by [heightPx] surface, spread over its whole height, so
     * the first frame already looks like rain that has been falling.
     *
     * @param pxPerDp Screen density, so lengths and speeds are the same physical size everywhere.
     */
    override fun resize(widthPx: Int, heightPx: Int, pxPerDp: Float) {
        if (widthPx == width.toInt() && heightPx == height.toInt() && pxPerDp == this.pxPerDp) return
        width = widthPx.toFloat()
        height = heightPx.toFloat()
        this.pxPerDp = pxPerDp

        val count = dropCountFor(widthPx = widthPx, heightPx = heightPx, pxPerDp = pxPerDp)
        glassStart = count - min(count / PARTICLES_PER_GLASS_DROP, MAX_GLASS_DROPS)
        x = FloatArray(count)
        y = FloatArray(count)
        length = FloatArray(count)
        thickness = FloatArray(count)
        localSlant = FloatArray(count)
        windResponse = FloatArray(count)
        fallSpeed = FloatArray(count)
        landingY = FloatArray(count)
        splashRadius = FloatArray(count)
        visible = BooleanArray(count)
        paletteIndex = IntArray(count)
        color = IntArray(count)

        val minLength = style.minLength.value * pxPerDp
        val maxLength = style.maxLength.value * pxPerDp
        val speed = if (style.speed.isFinite()) style.speed.coerceAtLeast(0f) else 0f
        for (index in 0 until count) {
            val depth = (index + random.nextFloat()) / count
            val onGlass = index >= glassStart
            length[index] = minLength + (maxLength - minLength) * depth
            thickness[index] = style.thickness.value * pxPerDp * (MIN_THICKNESS + THICKNESS_RANGE * depth)
            localSlant[index] = slantFor(index, windSlant)
            val responseMillis = FAR_WIND_RESPONSE_MILLIS * (1f - depth) + NEAR_WIND_RESPONSE_MILLIS * depth
            windResponse[index] = 1f / responseMillis
            val fallDpPerSecond = if (onGlass) {
                MIN_GLASS_FALL_DP_PER_SECOND + GLASS_FALL_RANGE_DP_PER_SECOND * random.nextFloat()
            } else {
                MIN_FALL_DP_PER_SECOND + FALL_RANGE_DP_PER_SECOND * depth
            }
            fallSpeed[index] = fallDpPerSecond * speed * pxPerDp / MILLIS_PER_SECOND
            splashRadius[index] = style.splashSize.value * pxPerDp * (MIN_SPLASH + SPLASH_RANGE * depth)
            val opacity = (style.minAlpha + (style.maxAlpha - style.minAlpha) * depth).coerceIn(0f, 1f)
            val tint = random.nextInt(style.colors.size)
            val base = style.colors[tint]
            paletteIndex[index] = tint
            color[index] = (base.toArgb() and 0x00FFFFFF) or ((base.alpha * opacity * 255).roundToInt() shl 24)
            x[index] = random.nextFloat() * width
            landingY[index] = if (onGlass) height + length[index] else landingFor(depth)
            // Anywhere above where it lands, so the first frames are not one burst of splashes.
            y[index] = random.nextFloat() * min(landingY[index], height)
            visible[index] = true
        }

        val splashes = if (style.splashes) min(count, MAX_SPLASHES) else 0
        splashX = FloatArray(splashes)
        splashY = FloatArray(splashes)
        splashMaxRadius = FloatArray(splashes)
        splashAge = FloatArray(splashes) { FREE }
        splashColor = IntArray(splashes)
        nextSplash = 0
    }

    /**
     * Moves every drop on by [elapsedMillis], splashing those that land and bringing them back
     * above the surface, and moves the wind, the showers and the splashes on with them.
     */
    override fun advance(elapsedMillis: Float) {
        if (!elapsedMillis.isFinite() || elapsedMillis <= 0f) return
        val step = elapsedMillis.coerceAtMost(MAX_STEP_MILLIS)
        advancePhases(gustPhases, GUST_PERIODS, step)
        advancePhases(showerPhases, SHOWER_PERIODS, step)
        windSlant = baseSlant() + style.gusts * MAX_GUST_SLANT * wave(gustPhases)
        intensity = 1f - style.showers * (HALF + HALF * wave(showerPhases))

        for (index in splashAge.indices) {
            if (splashAge[index] < 0f) continue
            splashAge[index] += step
            if (splashAge[index] >= SPLASH_MILLIS) splashAge[index] = FREE
        }

        val gustAcross = style.gusts * GUST_SHEAR * sin(TWO_PI * gustPhases[1])
        for (index in 0 until dropCount) {
            val fall = fallSpeed[index] * step
            if (!fall.isFinite()) continue
            val xBefore = x[index]
            val yBefore = y[index]
            val targetSlant = slantFor(index, windSlant + gustAcross * (2f * xBefore / width - 1f))
            localSlant[index] += (targetSlant - localSlant[index]) * (step * windResponse[index])
            val drift = fall * localSlant[index]
            if (yBefore + fall >= landingY[index] && fall > 0f) {
                val atImpact = ((landingY[index] - yBefore) / fall).coerceIn(0f, 1f)
                land(
                    index = index,
                    impactX = wrapX(value = xBefore + drift * atImpact),
                    splashAgeMillis = step * (1f - atImpact),
                )
            } else {
                y[index] = yBefore + fall
                x[index] = wrapX(value = xBefore + drift)
            }
        }
    }

    override fun draw(scope: DrawScope) {
        if (dropCount > 0) renderer.draw(scope = scope, simulation = this)
    }

    inline fun forEachStreak(draw: (Float, Float, Float, Float, Float, Int, Int) -> Unit) {
        for (index in 0 until glassStart) {
            if (!isDrawable(index)) continue
            draw(x[index], y[index], length[index], thickness[index], localSlant[index], paletteIndex[index], color[index])
        }
    }

    inline fun forEachGlassDrop(draw: (Float, Float, Float, Float, Float, Int) -> Unit) {
        for (index in glassStart until dropCount) {
            if (!isDrawable(index)) continue
            draw(x[index], y[index], length[index], thickness[index], localSlant[index], color[index])
        }
    }

    inline fun forEachSplash(draw: (Float, Float, Float, Float, Int) -> Unit) {
        for (index in splashAge.indices) {
            if (splashAge[index] < 0f || splashMaxRadius[index] <= 0f || splashColor[index] ushr 24 == 0) continue
            draw(splashX[index], splashY[index], splashMaxRadius[index], splashAge[index] / SPLASH_MILLIS, splashColor[index])
        }
    }

    private fun isDrawable(index: Int): Boolean =
        visible[index] && y[index] > 0f && y[index] - length[index] <= height &&
            length[index] > 0f && thickness[index] > 0f && color[index] ushr 24 != 0

    private fun wrapX(value: Float): Float {
        if (value >= 0f && value < width) return value
        val wrapped = value % width
        return if (wrapped < 0f) wrapped + width else wrapped
    }

    private fun land(index: Int, impactX: Float, splashAgeMillis: Float) {
        val landedOnSurface = landingY[index] <= height
        if (visible[index] && landedOnSurface && splashAge.isNotEmpty()) {
            val slot = nextSplash
            nextSplash = (nextSplash + 1) % splashAge.size
            splashX[slot] = impactX
            splashY[slot] = landingY[index]
            splashMaxRadius[slot] = splashRadius[index]
            splashColor[slot] = color[index]
            splashAge[slot] = splashAgeMillis
        }
        y[index] = -random.nextFloat() * height * RESPAWN_SPREAD
        x[index] = random.nextFloat() * width
        visible[index] = random.nextFloat() < intensity
        localSlant[index] = slantFor(index, windSlant)
    }

    private fun slantFor(index: Int, slant: Float): Float =
        if (index >= glassStart) GLASS_WIND_STRENGTH * slant else slant

    /**
     * Nearer drops land lower: the surface reads as ground seen from above. The nearest can land
     * past the bottom edge, where they fall out of sight without a splash.
     */
    private fun landingFor(depth: Float): Float {
        val spread = (random.nextFloat() - HALF) * LANDING_JITTER
        return height * (LANDING_TOP + LANDING_RANGE * depth + spread)
    }

    private fun baseSlant(): Float = style.wind.coerceIn(-1f, 1f) * MAX_SLANT

    private fun advancePhases(phases: FloatArray, periods: FloatArray, step: Float) {
        for (index in phases.indices) {
            phases[index] = (phases[index] + step / periods[index]) % 1f
        }
    }

    /**
     * Two sine waves of unrelated periods added and scaled to `-1..1`, so the motion never quite
     * repeats within a sitting.
     */
    private fun wave(phases: FloatArray): Float {
        val first = sin(TWO_PI * phases[0])
        val second = sin(TWO_PI * phases[1] + PHASE)
        return first * FIRST_WEIGHT + second * (1f - FIRST_WEIGHT)
    }

    private fun dropCountFor(widthPx: Int, heightPx: Int, pxPerDp: Float): Int {
        if (widthPx <= 0 || heightPx <= 0 || !pxPerDp.isFinite() || pxPerDp <= 0f || !style.density.isFinite()) return 0
        val areaDp = (widthPx / pxPerDp) * (heightPx / pxPerDp)
        val wanted = (areaDp * style.density.coerceIn(0f, 1f) * DROPS_PER_SQUARE_DP).roundToInt()
        return min(wanted, style.maxDrops)
    }

    private companion object {
        const val DROPS_PER_SQUARE_DP: Float = 0.0006f
        const val MIN_FALL_DP_PER_SECOND: Float = 350f
        const val FALL_RANGE_DP_PER_SECOND: Float = 650f
        const val PARTICLES_PER_GLASS_DROP: Int = 16
        const val MAX_GLASS_DROPS: Int = 6
        const val MIN_GLASS_FALL_DP_PER_SECOND: Float = 32f
        const val GLASS_FALL_RANGE_DP_PER_SECOND: Float = 36f
        const val GLASS_WIND_STRENGTH: Float = 0.12f
        const val MIN_THICKNESS: Float = 0.44f
        const val THICKNESS_RANGE: Float = 0.98f
        const val MAX_SLANT: Float = 0.35f
        const val MAX_GUST_SLANT: Float = 0.3f
        const val GUST_SHEAR: Float = 0.11f
        const val FAR_WIND_RESPONSE_MILLIS: Float = 310f
        const val NEAR_WIND_RESPONSE_MILLIS: Float = 135f
        const val RESPAWN_SPREAD: Float = 0.25f
        const val LANDING_TOP: Float = 0.46f
        const val LANDING_RANGE: Float = 0.62f
        const val LANDING_JITTER: Float = 0.16f
        const val MAX_SPLASHES: Int = 48
        const val MIN_SPLASH: Float = 0.4f
        const val SPLASH_RANGE: Float = 0.9f
        const val FREE: Float = -1f
        const val HALF: Float = 0.5f
        const val FIRST_WEIGHT: Float = 0.6f
        const val PHASE: Float = 1.3f
        const val TWO_PI: Float = 6.2831855f
        const val MAX_STEP_MILLIS: Float = 50f
        const val MILLIS_PER_SECOND: Float = 1000f

        val GUST_PERIODS: FloatArray = floatArrayOf(7_300f, 2_900f)
        val SHOWER_PERIODS: FloatArray = floatArrayOf(23_000f, 9_700f)
    }
}

private const val SPLASH_MILLIS: Float = 360f
