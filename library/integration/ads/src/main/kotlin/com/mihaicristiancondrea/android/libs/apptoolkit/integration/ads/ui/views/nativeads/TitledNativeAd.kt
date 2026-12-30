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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.NativeAdPresentation
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.states.NativeAdCache

/**
 * A small [NativeAdSlot] as a group of its own, for a page made of titled groups such as
 * `NothingFoundPage`. An ad that arrives after its page opens to its full height, so the groups
 * around it glide away instead of jumping.
 *
 * @param label The group's title. It must say the content is an ad; the default is "Sponsored Ad".
 * @param cache Keeps the ad while the group is out of composition, for a page that comes and goes as
 * someone types. Ignored without [cacheKey].
 */
@Composable
fun TitledNativeAd(
    adUnitId: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    cache: NativeAdCache? = null,
    cacheKey: Any? = null,
) {
    NativeAdSlot(
        adUnitId = adUnitId,
        presentation = NativeAdPresentation.TitledGroup,
        modifier = modifier.fillMaxWidth(),
        showContainer = false,
        label = label,
        cache = cache,
        cacheKey = cacheKey,
    )
}
