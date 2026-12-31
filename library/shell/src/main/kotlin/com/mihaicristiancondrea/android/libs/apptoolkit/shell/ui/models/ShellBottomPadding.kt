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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.constants.DimensionConstants

/**
 * What the shell draws over the end of a page: the bottom of [contentPadding] and the room the
 * docked mini player takes above it. The top and sides are zero, because the frame applies them.
 */
@Stable
internal data class ShellBottomPadding(
    private val contentPadding: PaddingValues,
    private val playerReserve: State<Dp>,
) : PaddingValues {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp = DimensionConstants.Level0

    override fun calculateTopPadding(): Dp = DimensionConstants.Level0

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp = DimensionConstants.Level0

    override fun calculateBottomPadding(): Dp = contentPadding.calculateBottomPadding() + playerReserve.value
}
