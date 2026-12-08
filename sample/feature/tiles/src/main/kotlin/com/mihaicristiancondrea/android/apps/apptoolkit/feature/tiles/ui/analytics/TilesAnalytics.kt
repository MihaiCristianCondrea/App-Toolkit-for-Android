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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen

/**
 * The Measure tab and the tools it opens. It still reports under the tab's earlier name, Numbers, so its
 * history in analytics stays one series.
 */
val MEASURE_SCREEN: TrackedScreen = TrackedScreen(name = "Numbers", className = "NumbersScreen")

/** The Play tab and the tools it opens. */
val PLAY_SCREEN: TrackedScreen = TrackedScreen(name = "Play", className = "PlayScreen")

/**
 * The Material Colors tool as a page of its own, as a Paint Chips widget chip opens it. Opened from
 * its Quick Tools card it is a sheet of the Quick Tools tab and reports as that tab.
 */
val MATERIAL_COLORS_SCREEN: TrackedScreen = TrackedScreen(name = "MaterialColors", className = "MaterialColorsToolScreen")
