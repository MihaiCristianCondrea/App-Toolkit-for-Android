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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers

import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.ShaderIncludeConstants

/**
 * Resolves AOSP `#include "shaders/..."` directives recursively, matching AOSP's
 * `GraphicsUtils.resolveShaderIncludes`.
 */
internal fun resolveAospShaderIncludes(
    source: String,
    readAsset: (String) -> String,
): String = source.replace(regex = ShaderIncludeConstants.SHADER_INCLUDE_REGEX) { match ->
    val includePath: String = match.groupValues[1]
    resolveAospShaderIncludes(source = readAsset(includePath), readAsset = readAsset)
}
