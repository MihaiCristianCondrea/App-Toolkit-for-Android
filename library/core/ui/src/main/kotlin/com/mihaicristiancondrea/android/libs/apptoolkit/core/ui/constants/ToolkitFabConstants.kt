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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants

import androidx.compose.ui.graphics.TransformOrigin

/** Motion of the floating action buttons. */
internal object ToolkitFabConstants {
    /** Buttons grow from, and shrink into, the corner they sit in. */
    val TRANSFORM_ORIGIN: TransformOrigin = TransformOrigin(pivotFractionX = 1f, pivotFractionY = 1f)
}
