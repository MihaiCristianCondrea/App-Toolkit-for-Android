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
    /** 0dp. */
    val Level0: Dp = 0.dp

    /** 1dp. */
    val Level1: Dp = 1.dp

    /** 2dp. */
    val Level2: Dp = 2.dp

    /** 3dp. */
    val Level3: Dp = 3.dp

    /** 4dp. */
    val Level4: Dp = 4.dp

    /** 6dp. */
    val Level6: Dp = 6.dp

    /** 8dp. */
    val Level8: Dp = 8.dp

    /** 10dp. */
    val Level10: Dp = 10.dp

    /** 12dp. */
    val Level12: Dp = 12.dp

    /** 14dp. */
    val Level14: Dp = 14.dp

    /** 16dp. */
    val Level16: Dp = 16.dp

    /** 20dp. */
    val Level20: Dp = 20.dp

    /** 24dp. */
    val Level24: Dp = 24.dp

    /** 28dp. */
    val Level28: Dp = 28.dp

    /** 32dp. */
    val Level32: Dp = 32.dp

    /** 40dp. */
    val Level40: Dp = 40.dp

    /** 48dp. */
    val Level48: Dp = 48.dp

    /** 56dp. */
    val Level56: Dp = 56.dp

    /** 64dp. */
    val Level64: Dp = 64.dp

    /** 72dp. */
    val Level72: Dp = 72.dp
}
