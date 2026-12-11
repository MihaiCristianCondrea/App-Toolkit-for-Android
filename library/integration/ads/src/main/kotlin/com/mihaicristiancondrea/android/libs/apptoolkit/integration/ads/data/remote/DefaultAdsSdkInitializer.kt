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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.remote

import android.Manifest
import android.content.Context
import android.util.Log
import androidx.annotation.RequiresPermission
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.AdMobAppIdConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local.AdMobAppIdDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local.ManifestAdMobAppIdDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.transformers.sanitizeAdMobAppId
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.constants.AdsDataLogTags
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * Default [AdsSdkInitializer] backed by [AdMobAppIdDataSource], [MobileAds.initialize], and
 * [AdsSdkState].
 *
 * Synchronization and readiness live on the process-wide [AdsSdkState] so concurrent callers and
 * recreated Koin graphs run SDK startup at most once per process. The SDK call runs on
 * [DispatcherProvider.io], and readiness is published only after `MobileAds.initialize` invokes its
 * completion listener.
 */
class DefaultAdsSdkInitializer internal constructor(
    private val context: Context,
    private val dispatchers: DispatcherProvider,
    private val adMobAppIdDataSource: AdMobAppIdDataSource,
    private val diagnostics: DiagnosticsReporter?,
    private val startSdk: suspend (Context, InitializationConfig) -> Unit,
) : AdsSdkInitializer {

    constructor(
        context: Context,
        dispatchers: DispatcherProvider,
        adMobAppIdDataSource: AdMobAppIdDataSource = ManifestAdMobAppIdDataSource(
            context = context,
            dispatchers = dispatchers,
        ),
        diagnostics: DiagnosticsReporter? = null,
    ) : this(
        context = context,
        dispatchers = dispatchers,
        adMobAppIdDataSource = adMobAppIdDataSource,
        diagnostics = diagnostics,
        startSdk = ::startMobileAdsSdk,
    )

    override val isReady: StateFlow<Boolean>
        get() = AdsSdkState.isReady

    override suspend fun ensureInitialized(disableNativeValidator: Boolean): Boolean {
        if (AdsSdkState.isSdkInitialized()) {
            AdsSdkState.markInitialized()
            return true
        }

        return AdsSdkState.initializationMutex.withLock {
            if (AdsSdkState.isSdkInitialized()) {
                AdsSdkState.markInitialized()
                return@withLock true
            }

            val adMobAppId: String = sanitizeAdMobAppId(adMobAppIdDataSource.adMobAppId()) ?: run {
                Log.e(
                    AdsDataLogTags.ADS_SDK_INITIALIZER,
                    "Skipping Mobile Ads initialization: the host app declares no valid " +
                        "${AdMobAppIdConstants.MANIFEST_METADATA_KEY} meta-data.",
                )
                diagnostics?.logBreadcrumb(
                    message = "Mobile Ads initialization skipped: missing AdMob app ID",
                )
                return@withLock false
            }

            try {
                withContext(context = dispatchers.io) {
                    val config: InitializationConfig = InitializationConfig.Builder(adMobAppId)
                        .apply { if (disableNativeValidator) setNativeValidatorDisabled() }
                        .build()
                    startSdk(context, config)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.w(
                    AdsDataLogTags.ADS_SDK_INITIALIZER,
                    "Failed to initialize the Mobile Ads SDK.",
                    error,
                )
                diagnostics?.recordNonFatal(
                    throwable = error,
                    attributes = mapOf(
                        "source" to AdsDataLogTags.ADS_SDK_INITIALIZER,
                        "action" to "ensureInitialized",
                    ),
                )
                return@withLock false
            }

            AdsSdkState.markInitialized()
            true
        }
    }
}

/**
 * Starts the Mobile Ads SDK and suspends until its initialization listener completes.
 *
 * `android.permission.INTERNET` is declared by this module's manifest rather than left to the host,
 * so the required permission merges in wherever the toolkit is consumed.
 */
@RequiresPermission(Manifest.permission.INTERNET)
private suspend fun startMobileAdsSdk(context: Context, config: InitializationConfig) {
    suspendCancellableCoroutine { continuation ->
        val completed = AtomicBoolean(false)
        continuation.invokeOnCancellation { completed.set(true) }
        MobileAds.initialize(context, config) {
            if (completed.compareAndSet(false, true) && continuation.isActive) {
                continuation.resume(Unit)
            }
        }
    }
}
