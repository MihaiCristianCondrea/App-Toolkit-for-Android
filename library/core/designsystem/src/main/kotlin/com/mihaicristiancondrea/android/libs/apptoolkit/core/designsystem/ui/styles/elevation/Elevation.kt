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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.elevation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.DimensionConstants

/**
 * Elevation levels read through [MaterialTheme.elevation], for tonal and shadow elevation. Each
 * level can be overridden on its own with `CompositionLocalProvider(LocalElevation provides ...)`.
 *
 * Defaults map Material 3's six elevation levels (`0, 1, 3, 6, 8, 12dp`) from [DimensionConstants].
 */
@Immutable
data class Elevation(
    val level0: Dp = DimensionConstants.Level0,
    val level1: Dp = DimensionConstants.Level1,
    val level2: Dp = DimensionConstants.Level3,
    val level3: Dp = DimensionConstants.Level6,
    val level4: Dp = DimensionConstants.Level8,
    val level5: Dp = DimensionConstants.Level12,
)

/** The active [Elevation]. Defaults to [Elevation] with Material 3's six elevation levels. */
val LocalElevation: ProvidableCompositionLocal<Elevation> = staticCompositionLocalOf { Elevation() }

/** The [Elevation] at the call site's position in the hierarchy. */
@Suppress("UnusedReceiverParameter")
val MaterialTheme.elevation: Elevation
    @Composable
    @ReadOnlyComposable
    get() = LocalElevation.current
