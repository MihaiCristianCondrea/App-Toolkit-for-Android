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

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.constants.AdsPreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.constants.AdsDataLogTags
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.data.constants.AdsRetryConstants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import java.io.IOException
import kotlin.time.Duration.Companion.seconds

/**
 * Ads preference stored in the shared `settings` Preferences DataStore.
 *
 * Owns the single eagerly started [adsEnabled] StateFlow. Constructing this class more than once
 * per process starts a second collector over the same preference, so it is registered as a
 * singleton and reached through the graph rather than built on demand.
 *
 * @param dataStore The shared `settings` Preferences DataStore.
 * @param dispatchers Supplies the IO dispatcher [adsEnabled] is collected on.
 * @param defaultAdsEnabled Whether ads are on until the person stores a choice.
 * @param diagnostics Receives breadcrumbs for read retries and a non-fatal when the read fails for
 * good; null records nothing.
 */
class DefaultAdsPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
    dispatchers: DispatcherProvider,
    override val defaultAdsEnabled: Boolean,
    private val diagnostics: DiagnosticsReporter? = null,
) : AdsPreferencesDataSource {

    private val scope = CoroutineScope(context = SupervisorJob() + dispatchers.io)

    override fun ads(default: Boolean): Flow<Boolean> =
        dataStore.data.map { preferences: Preferences ->
            preferences[AdsPreferenceKeys.ads] ?: default
        }.distinctUntilChanged()

    /**
     * The stored ads preference, collected eagerly on the IO dispatcher from construction until
     * [close].
     *
     * It starts as `false`: [defaultAdsEnabled] applies only after a successful read confirms the
     * key is absent, so no ad is requested on a guess before storage answers. While a read fails
     * with an [IOException] it is `false` and the read is retried after 1, 2, 4 … seconds, at most
     * 30 seconds apart, until storage recovers. Any other failure is recorded as a non-fatal and
     * leaves it `false` for the rest of the process.
     */
    override val adsEnabled: StateFlow<Boolean> = ads(default = defaultAdsEnabled)
        .retryWhen { failure, attempt ->
            if (failure !is IOException) return@retryWhen false
            Log.w(AdsDataLogTags.ADS_PREFERENCES, "Cannot read ads preference; disabling ads until storage recovers.", failure)
            diagnostics?.logBreadcrumb(
                message = "Ads preference read failed; retrying",
                attributes = mapOf("attempt" to attempt.toString()),
            )
            emit(value = false)
            val doublings: Int = attempt.coerceAtMost(maximumValue = AdsRetryConstants.MAX_DOUBLINGS).toInt()
            val delaySeconds: Long = (AdsRetryConstants.INITIAL_DELAY_SECONDS shl doublings)
                .coerceAtMost(maximumValue = AdsRetryConstants.MAX_DELAY_SECONDS)
            delay(duration = delaySeconds.seconds)
            true
        }
        .catch { failure ->
            Log.e(AdsDataLogTags.ADS_PREFERENCES, "Cannot observe ads preference; ads remain disabled.", failure)
            diagnostics?.recordNonFatal(
                throwable = failure,
                attributes = mapOf(
                    "source" to "DefaultAdsPreferencesDataSource",
                    "action" to "observeAdsEnabled",
                ),
            )
            emit(value = false)
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = false,
        )

    override val reduceAds: Flow<Boolean> = dataStore.data.map { preferences: Preferences ->
        preferences[AdsPreferenceKeys.reduceAds] ?: false
    }.distinctUntilChanged()

    override suspend fun saveAds(isChecked: Boolean) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[AdsPreferenceKeys.ads] = isChecked
        }
    }

    override suspend fun saveReduceAds(isChecked: Boolean) {
        dataStore.edit { preferences: MutablePreferences ->
            preferences[AdsPreferenceKeys.reduceAds] = isChecked
        }
    }

    /** Cancels the collection behind [adsEnabled]; it keeps its last value afterwards. */
    override fun close() {
        scope.cancel()
    }
}
