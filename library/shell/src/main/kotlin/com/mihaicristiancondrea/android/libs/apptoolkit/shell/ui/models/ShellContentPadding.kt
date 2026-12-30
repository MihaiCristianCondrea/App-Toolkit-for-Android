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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Stable
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

/**
 * The padding of the shell's scaffold, with a bottom that never drops below [systemInsets].
 *
 * The scaffold's own bottom is the height of the bottom bar, which shrinks to nothing as the bar
 * hides and would leave the end of a page under the system navigation bar.
 *
 * Every value is read when it is used. A page that applies it while laying out is only laid out
 * again as the bar slides or the keyboard opens, not composed again.
 */
@Stable
internal data class ShellContentPadding(
    private val scaffoldPadding: PaddingValues,
    private val systemInsets: WindowInsets,
    private val density: Density,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        scaffoldPadding.calculateLeftPadding(layoutDirection)

    override fun calculateTopPadding(): Dp = scaffoldPadding.calculateTopPadding()

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        scaffoldPadding.calculateRightPadding(layoutDirection)

    override fun calculateBottomPadding(): Dp =
        maxOf(scaffoldPadding.calculateBottomPadding(), with(density) { systemInsets.getBottom(this).toDp() })
}
