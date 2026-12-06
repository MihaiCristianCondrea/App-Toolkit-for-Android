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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.banners

import android.content.Context
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.remote.AdsSdkState
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.adapters.mainThreadPoster
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.analytics.AdLoadReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.AdsUiLogTags
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.effects.rememberAdsEnabled
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.models.AdsConfig
import org.koin.compose.getKoin
import org.koin.core.Koin
import java.util.concurrent.atomic.AtomicBoolean

/**
 * A Composable function that displays a banner ad from Google AdMob.
 *
 * This component handles the entire lifecycle of an `AdView`. It reads whether ads are enabled
 * from [rememberAdsEnabled] and only attempts to load an ad if they are. The banner's visibility
 * is animated, expanding when an ad is loaded and shrinking when it is hidden or fails to load.
 * Load failures are routed through [AdLoadReporter], and callbacks from replaced or disposed
 * requests are ignored so they cannot modify current UI state.
 *
 * The `AdView` is created with the composition's context, which is normally the Activity. Unloaded
 * views are destroyed as soon as they are replaced or hidden, while a rendered view remains valid
 * until its exit animation disposes the hosted [AndroidView], and each created `AdView` is
 * destroyed once.
 *
 * @param modifier The [Modifier] to be applied to the ad container. The height is determined
 * by `adsConfig.adSize`, while the width fills the maximum available space.
 * @param adsConfig The [AdsConfig] containing the ad unit ID and ad size for the banner ad.
 */
@Composable
fun AdBanner(
    modifier: Modifier = Modifier,
    adsConfig: AdsConfig,
) {
    if (LocalInspectionMode.current) return

    val showAds: Boolean = rememberAdsEnabled()
    val reporter: AdLoadReporter? = if (showAds) {
        val koin: Koin = getKoin()
        remember(koin) { koin.getOrNull<AdLoadReporter>() }
    } else {
        null
    }

    // Every entry point of the Mobile Ads SDK throws until MobileAds.initialize has run, and
    // initialization is asynchronous. Waiting on AdsSdkState keeps the banner from asking too early,
    // and re-keys this composable so the request starts as soon as the SDK is up.
    val isToolkitSdkReady: Boolean by AdsSdkState.isReady.collectAsStateWithLifecycle()

    AdBannerContent(
        modifier = modifier,
        adsConfig = adsConfig,
        showAds = showAds,
        isSdkInitialized = isToolkitSdkReady || AdsSdkState.isSdkInitialized(),
        reporter = reporter,
    )
}

@Composable
internal fun AdBannerContent(
    modifier: Modifier = Modifier,
    adsConfig: AdsConfig,
    showAds: Boolean,
    isSdkInitialized: Boolean,
    reporter: AdLoadReporter? = null,
    adViewFactory: (Context) -> AdView = ::AdView,
    requestBanner: (AdView, BannerAdRequest, AdLoadCallback<BannerAd>) -> Unit = AdView::loadAd,
    destroyAdView: (AdView) -> Unit = AdView::destroy,
) {
    val context: Context = LocalContext.current
    val requestState: BannerAdRequestState = remember(requestBanner) {
        BannerAdRequestState(requestBanner = requestBanner)
    }

    val activeEntry: ManagedBannerAdView? = remember(
        showAds,
        adsConfig.bannerAdUnitId,
        adsConfig.adSize,
        isSdkInitialized,
        adViewFactory,
    ) {
        if (!showAds || adsConfig.bannerAdUnitId.isBlank() || !isSdkInitialized) {
            null
        } else {
            runCatching { ManagedBannerAdView(adView = adViewFactory(context), destroy = destroyAdView) }
                .onFailure { throwable ->
                    if (reporter != null) {
                        reporter.onAdRequestNotStarted(
                            slotName = AdsUiLogTags.AD_BANNER,
                            adUnitId = adsConfig.bannerAdUnitId,
                            throwable = throwable,
                        )
                    } else {
                        Log.w(AdsUiLogTags.AD_BANNER, "Could not create an AdView.", throwable)
                    }
                }
                .getOrNull()
        }
    }

    var renderedEntry: ManagedBannerAdView? by remember { mutableStateOf(value = null) }
    val isVisible: Boolean = showAds && requestState.isAdLoaded && activeEntry != null
    if (isVisible) {
        renderedEntry = activeEntry
    }

    DisposableEffect(activeEntry) {
        onDispose {
            val entry = activeEntry
            if (entry != null && entry !== renderedEntry) {
                entry.destroyOnce()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            renderedEntry?.destroyOnce()
            activeEntry?.destroyOnce()
        }
    }

    DisposableEffect(activeEntry, showAds, adsConfig.bannerAdUnitId, adsConfig.adSize, reporter) {
        val currentAdView: AdView? = activeEntry?.adView
        if (!showAds || currentAdView == null || adsConfig.bannerAdUnitId.isBlank()) {
            requestState.reset()
        } else {
            requestState.load(
                adView = currentAdView,
                adsConfig = adsConfig,
                reporter = reporter,
            )
        }

        onDispose {
            requestState.reset()
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = expandVertically(),
        exit = shrinkVertically(),
    ) {
        val entry = renderedEntry ?: return@AnimatedVisibility
        // The factory runs once per AndroidView, so a replaced AdView needs a new AndroidView
        // instead of keeping the old one attached, while an exiting AdView stays alive until
        // AnimatedVisibility disposes this scope at the end of shrinkVertically().
        key(entry) {
            DisposableEffect(entry) {
                onDispose {
                    if (renderedEntry === entry) {
                        renderedEntry = null
                    }
                    entry.destroyOnce()
                }
            }
            AndroidView(
                modifier = modifier
                    .fillMaxWidth()
                    .height(adsConfig.adSize.height.dp),
                factory = { entry.adView },
            )
        }
    }
}

private class ManagedBannerAdView(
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
