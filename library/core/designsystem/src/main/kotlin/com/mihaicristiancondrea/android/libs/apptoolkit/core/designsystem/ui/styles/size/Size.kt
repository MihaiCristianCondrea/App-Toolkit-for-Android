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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.DimensionConstants

/**
 * Size scale for images, avatars and other graphics, read through [MaterialTheme.size] in the same
 * way as `MaterialTheme.shapes`. Each step can be overridden on its own for a subtree with
 * `CompositionLocalProvider(LocalSize provides Size(medium = 28.dp))`.
 *
 * Defaults come from [DimensionConstants], following Material 3's icon sizes from `16dp` to `64dp`.
 * A size outside the scale belongs in the owning module's `ui/constants`.
 */
@Immutable
data class Size(
    val extraSmall: Dp = DimensionConstants.Level16,
    val small: Dp = DimensionConstants.Level20,
    val medium: Dp = DimensionConstants.Level24,
    val large: Dp = DimensionConstants.Level32,
    val extraLarge: Dp = DimensionConstants.Level40,
    val extraExtraLarge: Dp = DimensionConstants.Level48,
    val huge: Dp = DimensionConstants.Level64,
)

/** The active [Size]. Defaults to [Size] with every step at its [DimensionConstants] level. */
val LocalSize: ProvidableCompositionLocal<Size> = staticCompositionLocalOf { Size() }

/** The [Size] at the call site's position in the hierarchy. */
@Suppress("UnusedReceiverParameter")
val MaterialTheme.size: Size
    @Composable
    @ReadOnlyComposable
    get() = LocalSize.current
