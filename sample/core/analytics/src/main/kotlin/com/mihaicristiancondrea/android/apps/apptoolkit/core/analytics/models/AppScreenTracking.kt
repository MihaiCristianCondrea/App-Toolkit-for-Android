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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.analytics.models

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.telemetry.models.TrackedScreen

/**
 * Screen telemetry identifiers that more than one sample feature reports under. A screen that one
 * feature owns is declared in that feature's `ui/analytics` package.
 */
object AppScreenTracking {
    object Screens {
        /** The Tiles tab, shared by the tiles feature and the "More apps" section it hosts. */
        val TOOLKIT_TILES = TrackedScreen(name = "ToolkitTiles", className = "ToolkitTilesScreen")
    }
}
