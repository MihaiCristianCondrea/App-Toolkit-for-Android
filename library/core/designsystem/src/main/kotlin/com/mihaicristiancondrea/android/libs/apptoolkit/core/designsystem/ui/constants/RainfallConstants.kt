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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants

/** Tuning of the software rain used where the runtime shader is unavailable. */
internal object RainfallConstants {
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
    const val SPLASH_MILLIS: Float = 360f
}
