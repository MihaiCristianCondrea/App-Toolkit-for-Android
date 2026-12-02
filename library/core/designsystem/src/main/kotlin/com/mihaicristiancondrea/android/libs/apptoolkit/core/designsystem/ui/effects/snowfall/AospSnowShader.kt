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
 *
 * Shader loading and uniform binding mirror AOSP Weather Effects
 * (platform/frameworks/libs/systemui, tag android-security-17.0.0_r3, weathereffects/graphics),
 * Copyright (C) 2023-2025 The Android Open Source Project, licensed under the Apache License,
 * Version 2.0 (http://www.apache.org/licenses/LICENSE-2.0).
 */

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall

import android.content.res.AssetManager
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.WeatherEffectsConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.AOSP_EMPTY_MASK_SHADER
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.AOSP_IDENTITY_MATRIX_3X3
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.computeAospWeatherAspectRatio
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.computeAospWeatherGridScale
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.weather.loadAospShaderFromAssets

/**
 * Computes AOSP `SnowEffect.updateGridSize` `(columns, rows)` for the given viewport width and
 * display density.
 */
internal fun computeAospSnowGridSize(widthPx: Float, density: Float): Pair<Float, Float> {
    val gridScale: Float = computeAospWeatherGridScale(widthPx = widthPx, density = density)
    return (WeatherEffectsConstants.SNOW_GRID_COLUMNS_BASE * gridScale) to
        (WeatherEffectsConstants.SNOW_GRID_ROWS_BASE * gridScale)
}

/**
 * Loads the verbatim AOSP `shaders/snow_effect.agsl` asset with its `#include` shaders and chains
 * `shaders/snow_flake_samples.agsl` directly as its `snowFlakeSamples` child shader.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun loadAospSnowShader(assets: AssetManager): RuntimeShader? = runCatching {
    val flakeSamplesShader: RuntimeShader = loadAospShaderFromAssets(
        assets = assets,
        assetPath = WeatherEffectsConstants.AOSP_SNOW_FLAKE_SAMPLES_SHADER_ASSET_PATH,
    ).apply {
        setFloatUniform(
            "canvasSize",
            WeatherEffectsConstants.SNOW_FLAKE_SAMPLES_BUFFER_WIDTH,
            WeatherEffectsConstants.SNOW_FLAKE_SAMPLES_BUFFER_HEIGHT,
        )
        setFloatUniform(
            "snowFlakeSamplesSize",
            WeatherEffectsConstants.SNOW_FLAKE_SAMPLES_SIZE.toFloat(),
        )
    }
    loadAospShaderFromAssets(
        assets = assets,
        assetPath = WeatherEffectsConstants.AOSP_SNOW_SHADER_ASSET_PATH,
    ).apply {
        // Transparent foreground keeps all five depth layers visible; empty accumulation disables
        // wallpaper subject-outline snow buildup when there is no segmented subject mask.
        setInputBuffer("foreground", AOSP_EMPTY_MASK_SHADER)
        setInputBuffer("accumulatedSnow", AOSP_EMPTY_MASK_SHADER)
        setInputShader("snowFlakeSamples", flakeSamplesShader)
        setFloatUniform(
            "snowFlakeSamplesSize",
            WeatherEffectsConstants.SNOW_FLAKE_SAMPLES_SIZE.toFloat(),
        )
        setFloatUniform("transformMatrixBitmap", AOSP_IDENTITY_MATRIX_3X3)
        setFloatUniform("transformMatrixWeather", AOSP_IDENTITY_MATRIX_3X3)
        setFloatUniform("transformMatrixAccumulation", AOSP_IDENTITY_MATRIX_3X3)
    }
}.getOrNull()

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun RuntimeShader.updateAospSnowUniforms(
    widthPx: Float,
    heightPx: Float,
    density: Float,
    timeSeconds: Float,
    style: SnowfallStyle,
) {
    val (gridColumns: Float, gridRows: Float) = computeAospSnowGridSize(
        widthPx = widthPx,
        density = density,
    )
    setFloatUniform("time", timeSeconds)
    setFloatUniform("screenSize", widthPx, heightPx)
    setFloatUniform(
        "screenAspectRatio",
        computeAospWeatherAspectRatio(widthPx = widthPx, heightPx = heightPx),
    )
    setFloatUniform("gridSize", gridColumns, gridRows)
    setFloatUniform("cellAspectRatio", gridColumns / gridRows)
    setFloatUniform("intensity", style.intensity.coerceIn(0f, 1f))
}
