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

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared dp level constants backing the design system's `Spacing`, `Size`, and `Elevation` scales.
 *
 * Each constant's numeric suffix matches its dp value so adding a new step never shifts existing
 * levels. In composables, prefer the semantic theme scales (`MaterialTheme.spacing`,
 * `MaterialTheme.size`, and `MaterialTheme.elevation`); use these constants when a non-composable
 * default needs a shared step.
 */
object DimensionConstants {
    val Level0: Dp = 0.dp
    val Level1: Dp = 1.dp
    val Level2: Dp = 2.dp
    val Level3: Dp = 3.dp
    val Level4: Dp = 4.dp
    val Level6: Dp = 6.dp
    val Level8: Dp = 8.dp
    val Level10: Dp = 10.dp
    val Level12: Dp = 12.dp
    val Level14: Dp = 14.dp
    val Level16: Dp = 16.dp
    val Level20: Dp = 20.dp
    val Level24: Dp = 24.dp
    val Level28: Dp = 28.dp
    val Level32: Dp = 32.dp
    val Level40: Dp = 40.dp
    val Level48: Dp = 48.dp
    val Level56: Dp = 56.dp
    val Level64: Dp = 64.dp
    val Level72: Dp = 72.dp
}
