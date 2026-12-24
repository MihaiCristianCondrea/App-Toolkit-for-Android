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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.transformers

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.BellAnimationConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.constants.BellStrikeConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.bell.models.BellWaveRipple
import kotlin.math.abs

internal fun bellAngle(elapsed: Float, direction: Int = 1, startAngle: Float = 0f): Float {
    val next = BellStrikeConstants.SWING.indexOfFirst { it.timeMillis > elapsed }
    if (next < 1) return 0f
    val before = BellStrikeConstants.SWING[next - 1]
    val after = BellStrikeConstants.SWING[next]
    val fromAngle = if (next == 1) startAngle else direction * before.angle
    val toAngle = direction * after.angle
    val position = (elapsed - before.timeMillis) / (after.timeMillis - before.timeMillis)
    val eased = position * position * (3f - 2f * position)
    return fromAngle + (toAngle - fromAngle) * eased
}

internal fun bellWaveRipple(
    elapsed: Float,
    impactIndex: Int,
    outer: Boolean,
): BellWaveRipple {
    val impact = BellStrikeConstants.IMPACTS[impactIndex]
    val ring = if (outer) BellStrikeConstants.OUTER_WAVE_RING else BellStrikeConstants.INNER_WAVE_RING
    val localElapsed = elapsed - (impact.timeMillis + ring.staggerMs)
    val totalMs = if (impactIndex == BellStrikeConstants.IMPACTS.lastIndex) ring.finalDurationMs else ring.durationMs
    if (localElapsed <= 0f || localElapsed >= totalMs) {
        return BellWaveRipple(
            alpha = 0f,
            scale = ring.startScale,
            strokeWidthDp = ring.startStrokeDp,
        )
    }
    val progress = (localElapsed / totalMs).coerceIn(0f, 1f)
    val remaining = 1f - progress
    val easedExpand = 1f - remaining * remaining * remaining
    val scale = ring.startScale + (ring.endScale - ring.startScale) * easedExpand
    val strokeWidthDp = ring.startStrokeDp + (ring.endStrokeDp - ring.startStrokeDp) * progress
    val energy = (abs(impact.angle) / BellAnimationConstants.MAX_IMPACT_ANGLE).coerceIn(0f, 1f)
    val envelope = if (localElapsed < ring.attackMs) {
        val rise = localElapsed / ring.attackMs
        1f - (1f - rise) * (1f - rise)
    } else {
        val decay = (localElapsed - ring.attackMs) / (totalMs - ring.attackMs)
        (1f - decay) * (1f - decay)
    }
    return BellWaveRipple(
        alpha = ring.peakAlpha * energy * envelope,
        scale = scale,
        strokeWidthDp = strokeWidthDp,
    )
}

internal fun bellCookieScale(elapsed: Float, startScale: Float = 1f): Float {
    if (elapsed <= 0f) return startScale
    if (elapsed >= BellAnimationConstants.SAMPLE_DURATION_MS) return 1f
    var pulse = 0f
    for (impact in BellStrikeConstants.IMPACTS) {
        val localElapsed = elapsed - impact.timeMillis
        if (localElapsed <= 0f || localElapsed >= BellAnimationConstants.COOKIE_PULSE_DURATION_MS) continue
        val energy = (abs(impact.angle) / BellAnimationConstants.MAX_IMPACT_ANGLE).coerceIn(0f, 1f)
        val envelope = if (localElapsed < BellAnimationConstants.COOKIE_ATTACK_MS) {
            val rise = localElapsed / BellAnimationConstants.COOKIE_ATTACK_MS
            1f - (1f - rise) * (1f - rise)
        } else {
            val decay = (localElapsed - BellAnimationConstants.COOKIE_ATTACK_MS) / (BellAnimationConstants.COOKIE_PULSE_DURATION_MS - BellAnimationConstants.COOKIE_ATTACK_MS)
            (1f - decay) * (1f - decay)
        }
        val candidate = energy * envelope
        if (candidate > pulse) pulse = candidate
    }
    val target = 1f + pulse * BellAnimationConstants.COOKIE_PULSE_SCALE
    if (startScale == 1f || elapsed >= BellAnimationConstants.COOKIE_ATTACK_MS) return target
    val blend = (elapsed / BellAnimationConstants.COOKIE_ATTACK_MS).coerceIn(0f, 1f)
    val eased = blend * blend * (3f - 2f * blend)
    return startScale + (target - startScale) * eased
}
