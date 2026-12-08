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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.controllers

import android.app.Activity
import android.util.Log
import androidx.lifecycle.Lifecycle
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAd
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailableAt
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.remote.AdsSdkInitializer
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.repositories.AdsSettingsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.constants.AdsUiLogTags
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.contracts.OnShowAdCompleteListener
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** How long an app open ad stays valid after loading; Google expires them after four hours. */
private val APP_OPEN_AD_LIFETIME: Duration = 4.hours

/**
 * Coordinates App Open ad loading, expiration, display, and lifecycle state on the injected main
 * dispatcher, delegating Mobile Ads SDK startup to [AdsSdkInitializer].
 *
 * It initializes the SDK only once ads are enabled ([AdsSettingsRepository.adsEnabled]) and UMP
 * lets the app request ads ([canRequestAds]), and keeps observing both, so either becoming true
 * later initializes the SDK without a process restart. Every ad surface waits for that
 * initialization, so no ad is requested before UMP allows it. It checks both user preferences and
 * host [Activity] availability before showing an [AppOpenAd].
 *
 * @param canRequestAds UMP's `canRequestAds()`, as `ConsentRepository.canRequestAds` publishes it:
 * true once consent from this or an earlier session allows ads, personalized or not.
 */
open class AppOpenAdController(
    private val dispatchers: DispatcherProvider,
    private val adsSdkInitializer: AdsSdkInitializer,
    private val adsSettingsRepository: AdsSettingsRepository,
    private val diagnostics: DiagnosticsReporter? = null,
    private val canRequestAds: StateFlow<Boolean> = MutableStateFlow(value = true),
) {
    private var appOpenAdManager: AppOpenAdManager? = null

    private val managerScope: CoroutineScope = CoroutineScope(context = SupervisorJob() + dispatchers.main)
    private var adsPreferenceJob: Job? = null

    /**
     * Initializes ads through [AdsSdkInitializer] once ads are enabled and UMP allows ad requests,
     * and observes both, so either becoming true later initializes the SDK without a process
     * restart. Until UMP allows it, which it does right after the session's consent update when
     * consent from an earlier session still holds, nothing is initialized or requested. Missing or
     * invalid app IDs skip initialization; no fallback publisher ID is supplied. A blank [appOpenUnitId] still initializes the SDK for other ad surfaces without
     * registering an App Open ad loader.
     *
     * Hosts must use this controller rather than initializing the Mobile Ads SDK separately. The
     * Next-Gen Mobile Ads SDK native ad validator overlay is disabled by default; pass
     * `disableNativeValidator = false` to enable it when testing native ad placements.
     */
    suspend fun initializeAds(
        appOpenUnitId: String,
        disableNativeValidator: Boolean = true,
    ) = withContext(context = dispatchers.main) {
        val canStart: Boolean = adsSettingsRepository.adsEnabled.value && canRequestAds.value
        if (canStart) {
            startAds(
                appOpenUnitId = appOpenUnitId,
                disableNativeValidator = disableNativeValidator,
            )
        }
        observeAdsPreference(
            initial = canStart,
            appOpenUnitId = appOpenUnitId,
            disableNativeValidator = disableNativeValidator,
        )
    }

    /**
     * Keeps the SDK in step with the ads preference and UMP's permission for the rest of the
     * process's life.
     *
     * Both are `StateFlow`s, so collecting them replays the [initial] value that [initializeAds]
     * has already acted on. That replay is skipped; any later value, including one that changed
     * between the read and the subscription, still starts ads.
     */
    private fun observeAdsPreference(
        initial: Boolean,
        appOpenUnitId: String,
        disableNativeValidator: Boolean,
    ) {
        if (adsPreferenceJob != null) return
        adsPreferenceJob = managerScope.launch {
            combine(adsSettingsRepository.adsEnabled, canRequestAds) { enabled, allowed -> enabled && allowed }
                .distinctUntilChanged()
                .dropWhile { it == initial }
                .collect { canStart ->
                    if (canStart) {
                        startAds(
                            appOpenUnitId = appOpenUnitId,
                            disableNativeValidator = disableNativeValidator,
                        )
                    }
                }
        }
    }

    private suspend fun startAds(appOpenUnitId: String, disableNativeValidator: Boolean) {
        if (!ensureAdsSdkInitialized(disableNativeValidator = disableNativeValidator)) return
        if (appOpenUnitId.isBlank()) return
        if (appOpenAdManager == null) {
            appOpenAdManager = AppOpenAdManager(appOpenUnitId = appOpenUnitId)
        }
    }

    /**
     * Delegates one-time Mobile Ads SDK initialization and readiness publication to
     * [AdsSdkInitializer].
     *
     * @param disableNativeValidator Disables the Next-Gen SDK native ad validator overlay.
     *   Defaults to `true` (off); pass `false` to opt in while testing native ad placements.
     * @return `false` when the host provides no valid AdMob application ID or initialization fails.
     */
    suspend fun ensureAdsSdkInitialized(disableNativeValidator: Boolean = true): Boolean =
        adsSdkInitializer.ensureInitialized(disableNativeValidator = disableNativeValidator)

    /**
     * Displays an ad if one has been loaded.
     *
     * The check runs inside the provided [scope] so callers can decide
     * where the asynchronous work should live.
     */
    fun showAdIfAvailable(activity: Activity, scope: CoroutineScope) {
        showAdIfAvailable(activity = activity, scope = scope) {}
    }

    /**
     * Displays an ad if one has been loaded and notifies [onShowAdCompleteListener] once the ad
     * closes, fails to show, is skipped, is concurrently requested, or is unavailable.
     *
     * The check runs inside the provided [scope] so callers can decide
     * where the asynchronous work should live.
     */
    fun showAdIfAvailable(
        activity: Activity,
        scope: CoroutineScope,
        onShowAdCompleteListener: OnShowAdCompleteListener,
    ) {
        scope.launch(context = dispatchers.main) {
            val manager: AppOpenAdManager = appOpenAdManager ?: run {
                onShowAdCompleteListener.onShowAdComplete()
                return@launch
            }
            manager.showAdIfAvailable(
                activity = activity,
                onShowAdCompleteListener = onShowAdCompleteListener,
            )
        }
    }

    /** Stops preference observation and drops later SDK callbacks when the owning graph closes. */
    fun close() {
        managerScope.cancel()
    }

    private inner class AppOpenAdManager(private val appOpenUnitId: String) {
        private var appOpenAd: AppOpenAd? = null
        private var isLoadingAd: Boolean = false
        var isShowingAd: Boolean = false
        private var isDisplayRequestInFlight: Boolean = false
        private var loadMark: TimeMark? = null

        /** Loads a new ad if none is available. */
        fun loadAd() {
            if (isLoadingAd || isAdAvailable()) {
                return
            }
            isLoadingAd = true
            try {
                val request: AdRequest = AdRequest.Builder(appOpenUnitId).build()
                AppOpenAd.load(
                    request,
                    object : AdLoadCallback<AppOpenAd> {
                        override fun onAdLoaded(ad: AppOpenAd) {
                            managerScope.launch {
                                appOpenAd = ad
                                isLoadingAd = false
                                loadMark = TimeSource.Monotonic.markNow()
                            }
                        }

                        override fun onAdFailedToLoad(adError: LoadAdError) {
                            managerScope.launch {
                                isLoadingAd = false
                            }
                        }
                    },
                )
            } catch (error: Exception) {
                isLoadingAd = false
                Log.w(AdsUiLogTags.APP_OPEN_AD_CONTROLLER, "Failed to request an App Open ad.", error)
                diagnostics?.recordNonFatal(
                    throwable = error,
                    attributes = mapOf(
                        "source" to AdsUiLogTags.APP_OPEN_AD_CONTROLLER,
                        "action" to "loadAd",
                    ),
                )
            }
        }

        /** Whether the loaded ad is younger than [APP_OPEN_AD_LIFETIME], after which it expires. */
        private fun wasLoadTimeLessThanNHoursAgo(): Boolean =
            loadMark?.let { mark -> mark.elapsedNow() < APP_OPEN_AD_LIFETIME } == true

        private fun isAdAvailable(): Boolean = (appOpenAd != null) && wasLoadTimeLessThanNHoursAgo()

        /** Displays the ad if available and the host activity is resumed, otherwise triggers a reload. */
        suspend fun showAdIfAvailable(
            activity: Activity,
            onShowAdCompleteListener: OnShowAdCompleteListener,
        ) {
            if (isShowingAd || isDisplayRequestInFlight) {
                onShowAdCompleteListener.onShowAdComplete()
                return
            }
            if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
                onShowAdCompleteListener.onShowAdComplete()
                return
            }
            if (!adsSettingsRepository.adsEnabled.value) {
                onShowAdCompleteListener.onShowAdComplete()
                return
            }

            isDisplayRequestInFlight = true
            var listenerNotified = false
            fun notifyCompleteOnce() {
                if (!listenerNotified) {
                    listenerNotified = true
                    onShowAdCompleteListener.onShowAdComplete()
                }
            }

            try {
                val shouldReduceAds: Boolean = try {
                    adsSettingsRepository.observeReduceAds().first()
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    Log.w(
                        AdsUiLogTags.APP_OPEN_AD_CONTROLLER,
                        "Cannot read reduce-ads preference; skipping App Open ad.",
                        error,
                    )
                    diagnostics?.recordNonFatal(
                        throwable = error,
                        attributes = mapOf(
                            "source" to AdsUiLogTags.APP_OPEN_AD_CONTROLLER,
                            "action" to "observeReduceAds",
                        ),
                    )
                    notifyCompleteOnce()
                    return
                }

                if (shouldReduceAds || !adsSettingsRepository.adsEnabled.value) {
                    notifyCompleteOnce()
                    return
                }
                if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
                    notifyCompleteOnce()
                    return
                }
                if (!isAdAvailable()) {
                    appOpenAd = null
                    notifyCompleteOnce()
                    loadAd()
                    return
                }

                val ad: AppOpenAd = appOpenAd ?: run {
                    notifyCompleteOnce()
                    loadAd()
                    return
                }

                ad.adEventCallback = object : AppOpenAdEventCallback {
                    override fun onAdDismissedFullScreenContent() {
                        managerScope.launch {
                            appOpenAd = null
                            isShowingAd = false
                            notifyCompleteOnce()
                            loadAd()
                        }
                    }

                    override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                        managerScope.launch {
                            appOpenAd = null
                            isShowingAd = false
                            notifyCompleteOnce()
                            loadAd()
                        }
                    }

                    override fun onAdShowedFullScreenContent() {
                        managerScope.launch {
                            isShowingAd = true
                        }
                    }
                }
                isShowingAd = true
                try {
                    ad.show(activity)
                } catch (error: Exception) {
                    appOpenAd = null
                    isShowingAd = false
                    Log.w(AdsUiLogTags.APP_OPEN_AD_CONTROLLER, "Failed to display the App Open ad.", error)
                    diagnostics?.recordNonFatal(
                        throwable = error,
                        attributes = mapOf(
                            "source" to AdsUiLogTags.APP_OPEN_AD_CONTROLLER,
                            "action" to "showAd",
                        ),
                    )
                    notifyCompleteOnce()
                    loadAd()
                }
            } finally {
                isDisplayRequestInFlight = false
            }
        }
    }
}
