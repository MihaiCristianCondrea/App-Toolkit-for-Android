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

/** Asset paths, uniform names, and AOSP layout/timing parameters for weather effects. */
internal object WeatherEffectsConstants {
    const val AOSP_RAIN_SHADER_ASSET_PATH: String = "shaders/rain_shower_layer.agsl"
    const val AOSP_SNOW_SHADER_ASSET_PATH: String = "shaders/snow_effect.agsl"
    const val AOSP_SNOW_FLAKE_SAMPLES_SHADER_ASSET_PATH: String = "shaders/snow_flake_samples.agsl"
    const val AOSP_WEATHER_BACKGROUND_UNIFORM: String = "background"

    /** A shader transform that changes nothing. */
    val AOSP_IDENTITY_MATRIX_3X3: FloatArray = floatArrayOf(
        1f, 0f, 0f,
        0f, 1f, 0f,
        0f, 0f, 1f,
    )

    const val AOSP_DEFAULT_WIDTH_DP: Float = 1080f / 2.625f
    const val COMPACT_WIDTH_BREAKPOINT_DP: Float = 600f
    const val MEDIUM_WIDTH_BREAKPOINT_DP: Float = 840f
    const val MAX_FRAME_DELTA_SECONDS: Float = 0.1f

    /** Matches AOSP SnowEffect's default steady-state snowSpeed (0.8f). */
    const val AOSP_SNOW_BASE_SPEED: Float = 0.8f
    const val SNOW_GRID_COLUMNS_BASE: Float = 7f
    const val SNOW_GRID_ROWS_BASE: Float = 2f
    const val SNOW_FLAKE_SAMPLES_COLUMN_COUNT: Int = 14
    const val SNOW_FLAKE_SAMPLES_ROW_COUNT: Int = 4
    const val SNOW_FLAKE_SAMPLES_SIZE: Int = 100
    const val SNOW_FLAKE_SAMPLES_BUFFER_WIDTH: Float =
        (SNOW_FLAKE_SAMPLES_COLUMN_COUNT * SNOW_FLAKE_SAMPLES_SIZE).toFloat()
    const val SNOW_FLAKE_SAMPLES_BUFFER_HEIGHT: Float =
        (SNOW_FLAKE_SAMPLES_ROW_COUNT * SNOW_FLAKE_SAMPLES_SIZE).toFloat()
}
