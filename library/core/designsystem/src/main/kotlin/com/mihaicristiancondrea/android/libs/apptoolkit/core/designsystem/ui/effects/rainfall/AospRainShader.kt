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
 * Copyright (C) 2023-2024 The Android Open Source Project, licensed under the Apache License,
 * Version 2.0 (http://www.apache.org/licenses/LICENSE-2.0).
 */

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall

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
 * Loads the verbatim AOSP `shaders/rain_shower_layer.agsl` asset with its `#include` shaders and
 * binds its static inputs (`foreground`, `outlineBuffer`, and identity transform matrices).
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun loadAospRainShader(assets: AssetManager): RuntimeShader? = runCatching {
    loadAospShaderFromAssets(
        assets = assets,
        assetPath = WeatherEffectsConstants.AOSP_RAIN_SHADER_ASSET_PATH,
    ).apply {
        // Transparent foreground keeps all three rain depth layers visible; zero outline disables
        // wallpaper subject-cutout splashes when there is no segmented subject mask.
        setInputBuffer("foreground", AOSP_EMPTY_MASK_SHADER)
        setInputBuffer("outlineBuffer", AOSP_EMPTY_MASK_SHADER)
        setFloatUniform("transformMatrixBitmap", AOSP_IDENTITY_MATRIX_3X3)
        setFloatUniform("transformMatrixWeather", AOSP_IDENTITY_MATRIX_3X3)
    }
}.getOrNull()

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun RuntimeShader.updateAospRainUniforms(
    widthPx: Float,
    heightPx: Float,
    density: Float,
    timeSeconds: Float,
    style: RainfallStyle,
) {
    setFloatUniform("time", timeSeconds)
    setFloatUniform("screenSize", widthPx, heightPx)
    setFloatUniform(
        "screenAspectRatio",
        computeAospWeatherAspectRatio(widthPx = widthPx, heightPx = heightPx),
    )
    setFloatUniform(
        "gridScale",
        computeAospWeatherGridScale(widthPx = widthPx, density = density),
    )
    setFloatUniform("intensity", style.intensity.coerceIn(0f, 1f))
}
