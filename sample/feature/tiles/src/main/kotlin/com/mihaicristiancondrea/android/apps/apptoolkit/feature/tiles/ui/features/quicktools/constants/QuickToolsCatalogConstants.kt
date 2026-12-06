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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.constants

/**
 * Category filtering and native ad placement constants owned by the Quick Tools workspace.
 */
internal object QuickToolsCatalogConstants {
    /** Category identifiers rendered in Measure or Play instead of Quick Tools. */
    val EXCLUDED_CATEGORY_IDS: Set<String> = setOf("chance", "measure", "toys")

    /**
     * Candidate categories after which the Quick Tools native ad appears. The last visible match
     * wins so devices without torch tools still anchor the ad after Sensors.
     */
    val AD_ANCHOR_CATEGORY_IDS: Set<String> = setOf("sensors", "system")

    /** Cache key identifying the Quick Tools native ad slot within the screen-owned ad cache. */
    const val NATIVE_AD_CACHE_KEY: String = "quick_tools"
}
