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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.mappers

import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.UiMediaScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.window.AppWindowWidthSizeClass

/**
 * Maps a [WindowSizeClass] to the extended [AppWindowWidthSizeClass] values.
 */
fun WindowSizeClass.toAppWindowWidthSizeClass(): AppWindowWidthSizeClass = when {
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXTRA_LARGE_LOWER_BOUND) -> AppWindowWidthSizeClass.ExtraLarge
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND) -> AppWindowWidthSizeClass.Large
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> AppWindowWidthSizeClass.Expanded
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> AppWindowWidthSizeClass.Medium
    else -> AppWindowWidthSizeClass.Compact
}

/**
 * Maps a window width in [Dp] to [AppWindowWidthSizeClass] using the Jetpack WindowSizeClass V2
 * breakpoints (`600dp`, `840dp`, `1200dp`, `1600dp`).
 */
fun Dp.toAppWindowWidthSizeClass(): AppWindowWidthSizeClass = when {
    this >= WindowSizeClass.WIDTH_DP_EXTRA_LARGE_LOWER_BOUND.dp -> AppWindowWidthSizeClass.ExtraLarge
    this >= WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND.dp -> AppWindowWidthSizeClass.Large
    this >= WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND.dp -> AppWindowWidthSizeClass.Expanded
    this >= WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND.dp -> AppWindowWidthSizeClass.Medium
    else -> AppWindowWidthSizeClass.Compact
}

/**
 * Maps [UiMediaScope.windowWidth] to [AppWindowWidthSizeClass].
 *
 * Call inside [androidx.compose.ui.derivedMediaQuery] rather than [androidx.compose.ui.mediaQuery]
 * so compositions only recompose when the width bucket changes during a resize.
 */
@ExperimentalMediaQueryApi
fun UiMediaScope.toAppWindowWidthSizeClass(): AppWindowWidthSizeClass =
    windowWidth.toAppWindowWidthSizeClass()

/**
 * Computes a V2 [WindowSizeClass] from [UiMediaScope.windowWidth] and [UiMediaScope.windowHeight].
 *
 * Call inside [androidx.compose.ui.derivedMediaQuery] rather than [androidx.compose.ui.mediaQuery]
 * so compositions only recompose when the computed size class changes during a resize.
 */
@ExperimentalMediaQueryApi
fun UiMediaScope.toWindowSizeClass(): WindowSizeClass =
    WindowSizeClass.BREAKPOINTS_V2.computeWindowSizeClass(
        widthDp = windowWidth.value,
        heightDp = windowHeight.value,
    )
