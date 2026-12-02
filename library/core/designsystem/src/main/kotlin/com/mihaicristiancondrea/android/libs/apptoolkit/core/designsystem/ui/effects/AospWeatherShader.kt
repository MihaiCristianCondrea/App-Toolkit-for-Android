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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects

import android.content.res.AssetManager
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi

private val SHADER_INCLUDE_REGEX: Regex = Regex(pattern = """[ \t]*#include +"([\w\d./]+)"""")

/**
 * Resolves AOSP `#include "shaders/..."` directives recursively, matching AOSP's
 * `GraphicsUtils.resolveShaderIncludes`.
 */
internal fun resolveAospShaderIncludes(
    source: String,
    readAsset: (String) -> String,
): String = source.replace(regex = SHADER_INCLUDE_REGEX) { match ->
    val includePath: String = match.groupValues[1]
    resolveAospShaderIncludes(source = readAsset(includePath), readAsset = readAsset)
}

/**
 * Loads an AOSP AGSL shader asset and recursively resolves its `#include "shaders/..."` directives.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun loadAospShaderFromAssets(
    assets: AssetManager,
    assetPath: String,
): RuntimeShader {
    val rawShader: String = readAssetText(assets = assets, path = assetPath)
    val resolvedShader: String = resolveAospShaderIncludes(source = rawShader) { includePath ->
        readAssetText(assets = assets, path = includePath)
    }
    return RuntimeShader(resolvedShader)
}

private fun readAssetText(assets: AssetManager, path: String): String =
    assets.open(path).bufferedReader().use { reader -> reader.readText() }
