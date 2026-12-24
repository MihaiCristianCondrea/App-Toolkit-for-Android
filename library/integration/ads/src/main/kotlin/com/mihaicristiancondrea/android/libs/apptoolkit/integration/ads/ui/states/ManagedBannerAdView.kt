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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.states

import android.util.Log
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.AdsUiLogTags
import java.util.concurrent.atomic.AtomicBoolean

internal class ManagedBannerAdView(
    val adView: AdView,
    private val destroy: (AdView) -> Unit,
) {
    private val destroyed = AtomicBoolean(false)

    fun destroyOnce() {
        if (!destroyed.compareAndSet(false, true)) return
        runCatching { destroy(adView) }
            .onFailure { throwable ->
                Log.w(AdsUiLogTags.AD_BANNER, "Could not destroy an AdView.", throwable)
            }
    }
}
