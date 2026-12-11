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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models

import androidx.compose.runtime.Immutable
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize

/**
 * Data class representing the configuration for displaying ads.
 *
 * @property bannerAdUnitId The unique identifier for the banner ad unit. Defaults to an empty string.
 * @property adSize The size of the ad to be displayed. Defaults to [AdSize.BANNER].
 */
@Immutable
data class AdsConfig(
    val bannerAdUnitId: String = "",
    val adSize: AdSize = AdSize.BANNER,
)