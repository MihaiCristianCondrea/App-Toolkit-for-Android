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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.DimensionConstants

/**
 * Spacing scale read through [MaterialTheme.spacing], in the same way `MaterialTheme.shapes` is
 * read. Each step can be overridden on its own for a subtree with
 * `CompositionLocalProvider(LocalSpacing provides Spacing(large = 18.dp))`.
 *
 * Defaults come from [DimensionConstants] and follow Material 3's shape corner scale (`0dp` to
 * `72dp`).
 */
@Immutable
data class Spacing(
    val none: Dp = DimensionConstants.Level0,
    val extraTiny: Dp = DimensionConstants.Level2,
    val extraSmall: Dp = DimensionConstants.Level4,
    val extraSmallIncreased: Dp = DimensionConstants.Level6,
    val small: Dp = DimensionConstants.Level8,
    val smallIncreased: Dp = DimensionConstants.Level10,
    val medium: Dp = DimensionConstants.Level12,
    val mediumIncreased: Dp = DimensionConstants.Level14,
    val large: Dp = DimensionConstants.Level16,
    val largeIncreased: Dp = DimensionConstants.Level20,
    val extraLargeCompact: Dp = DimensionConstants.Level24,
    val extraLarge: Dp = DimensionConstants.Level28,
    val extraLargeIncreased: Dp = DimensionConstants.Level32,
    val extraExtraLargeCompact: Dp = DimensionConstants.Level40,
    val extraExtraLarge: Dp = DimensionConstants.Level48,
    val extraExtraLargeIncreased: Dp = DimensionConstants.Level56,
    val huge: Dp = DimensionConstants.Level64,
    val extraHuge: Dp = DimensionConstants.Level72,
)

/** The active [Spacing]. Defaults to [Spacing] with every step at its [DimensionConstants] level. */
val LocalSpacing: ProvidableCompositionLocal<Spacing> = staticCompositionLocalOf { Spacing() }

/** The [Spacing] at the call site's position in the hierarchy. */
@Suppress("UnusedReceiverParameter")
val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current
