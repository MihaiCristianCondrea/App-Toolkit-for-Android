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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Persisted ads preference.
 *
 * [adsEnabled] is the value both the SDK initializer and the ad views must read. A view that read
 * the preference separately, with a different default, could request ads the SDK was never
 * initialized for.
 */
interface AdsPreferencesDataSource {
    /** Whether ads are on for an install that has never stored the preference. */
    val defaultAdsEnabled: Boolean

    /** Shared ads preference. Disabled until storage answers and while its read is failing. */
    val adsEnabled: StateFlow<Boolean>

    /** Emits whether App Open ads should be suppressed. */
    val reduceAds: Flow<Boolean>

    /** Emits the ads preference with a caller-supplied default. */
    fun ads(default: Boolean): Flow<Boolean>

    /** Stores whether ads are on; [adsEnabled] and [ads] emit the new value. */
    suspend fun saveAds(isChecked: Boolean)

    /** Stores whether App Open ads are suppressed; [reduceAds] emits the new value. */
    suspend fun saveReduceAds(isChecked: Boolean)

    /** Stops the sharing coroutine backing [adsEnabled]. */
    fun close()
}
