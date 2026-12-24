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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.AdLoadReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.AdsUiLogTags
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.mainThreadPoster
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig

/**
 * Tracks banner load state across request generations so callbacks from superseded or disposed
 * requests cannot overwrite current UI state or report stale failures.
 */
internal class BannerAdRequestState(
    private val postToMain: (() -> Unit) -> Unit = mainThreadPoster(),
    private val requestBanner: (AdView, BannerAdRequest, AdLoadCallback<BannerAd>) -> Unit = AdView::loadAd,
) {
    var isAdLoaded: Boolean by mutableStateOf(value = false)
        private set

    private var generation: Int = 0

    fun reset() {
        generation++
        isAdLoaded = false
    }

    fun load(
        adView: AdView,
        adsConfig: AdsConfig,
        reporter: AdLoadReporter?,
        slotName: String = AdsUiLogTags.AD_BANNER,
    ) {
        val requestGeneration: Int = ++generation
        isAdLoaded = false

        if (adsConfig.bannerAdUnitId.isBlank()) return

        runCatching {
            val adRequest: BannerAdRequest = BannerAdRequest.Builder(
                adsConfig.bannerAdUnitId,
                adsConfig.adSize,
            ).build()
            requestBanner(
                adView,
                adRequest,
                object : AdLoadCallback<BannerAd> {
                    override fun onAdLoaded(ad: BannerAd) {
                        postToMain {
                            if (requestGeneration != generation) return@postToMain
                            isAdLoaded = true
                        }
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        postToMain {
                            if (requestGeneration != generation) return@postToMain
                            isAdLoaded = false
                            reporter?.onAdFailedToLoad(
                                slotName = slotName,
                                adUnitId = adsConfig.bannerAdUnitId,
                                errorCode = adError.code.toString(),
                                errorMessage = adError.message,
                            )
                        }
                    }
                },
            )
        }.onFailure { throwable ->
            if (requestGeneration != generation) return@onFailure
            isAdLoaded = false
            if (reporter != null) {
                reporter.onAdRequestNotStarted(
                    slotName = slotName,
                    adUnitId = adsConfig.bannerAdUnitId,
                    throwable = throwable,
                )
            } else {
                Log.w(
                    AdsUiLogTags.AD_BANNER,
                    "Banner ad request for '${adsConfig.bannerAdUnitId}' could not be started.",
                    throwable,
                )
            }
        }
    }
}
