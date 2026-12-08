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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.extensions.grantsUnsetConsent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.StandardDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.TelemetryCollection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.storageCall
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.constants.ConsentTimeoutConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.exceptions.ConsentException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.local.ConsentPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.remote.ConsentRemoteDataSource
import java.io.Closeable
import java.lang.ref.WeakReference
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Implementation of [ConsentRepository] that delegates UMP work to a remote data source.
 *
 * @param diagnostics breadcrumbs that trace the consent lifecycle; the repository reports no
 * analytics events.
 * @param collection applies the person's consent to the telemetry SDKs' collection switches.
 * @param dispatchers supplies the main dispatcher for the owned consent round-trip scope when
 * [requestScope] is not provided.
 * @param requestScope optional caller-owned scope for shared consent round trips (typically used
 * in tests). When `null`, the repository owns a `SupervisorJob` scope on `dispatchers.main` and
 * cancels it in [close].
 */
class DefaultConsentRepository(
    private val remote: ConsentRemoteDataSource,
    private val local: ConsentPreferencesDataSource,
    private val buildInfo: BuildInfo,
    private val diagnostics: DiagnosticsReporter,
    private val collection: TelemetryCollection,
    dispatchers: DispatcherProvider = StandardDispatchers(),
    requestScope: CoroutineScope? = null,
) : ConsentRepository, Closeable {

    private val ownsScope: Boolean = requestScope == null
    private val requestScope: CoroutineScope =
        requestScope ?: CoroutineScope(context = SupervisorJob() + dispatchers.main)

    override val canRequestAds: StateFlow<Boolean>
        get() = remote.canRequestAds

    override val isPrivacyOptionsRequired: StateFlow<Boolean>
        get() = remote.isPrivacyOptionsRequired

    private val requestMutex = Mutex()
    @Volatile
    private var inFlightRequest: InFlightConsentRequest? = null

    /**
     * Requests consent, sharing one UMP round trip between callers that ask at the same time, since
     * overlapping requests drive the SDK into the failure path that crashes the process from its
     * own executor. A host that is finishing, destroyed, or rotating is rejected before UMP is
     * called.
     *
     * The flight is keyed on [showIfRequired], so an explicit request for the form never takes the
     * answer of one that shows it only when required. A caller joins only a request whose host is
     * still alive. Incompatible requests wait for the active SDK operation before starting.
     * A stale host is waited for at most [ConsentTimeoutConstants.STALE_REQUEST_WAIT_MS]; a timeout fails the new caller
     * and leaves the active operation tracked, so it cannot overlap another SDK request.
     *
     * The round trip runs in [requestScope], not in the caller: a caller that is cancelled stops
     * waiting, but the round trip, and UMP's operation within it, stay tracked until UMP answers, so
     * a later request joins or waits for it rather than overlapping it. No failure changes the
     * stored or applied consent.
     */
    override suspend fun requestConsent(
        host: ConsentHost,
        showIfRequired: Boolean,
    ) {
        val hostName: String = host.activity::class.java.name
        diagnostics.logBreadcrumb(
            message = "Consent request started",
            attributes = mapOf(
                "host" to hostName,
                "showIfRequired" to showIfRequired.toString(),
            ),
        )
        if (!host.activity.isAvailable) {
            diagnostics.logBreadcrumb(
                message = "Consent request skipped for a finishing host",
                attributes = mapOf("host" to hostName),
            )
            throw ConsentException(
                reason = ConsentException.Reason.HOST_UNAVAILABLE,
                message = "Consent host is finishing, destroyed, or changing configurations.",
            )
        }

        while (true) {
            if (!host.activity.isAvailable) {
                throw ConsentException(
                    reason = ConsentException.Reason.HOST_UNAVAILABLE,
                    message = "Consent host is finishing, destroyed, or changing configurations.",
                )
            }
            val (request, canJoin) = requestMutex.withLock {
                val current = inFlightRequest?.takeUnless { it.result.isCompleted }
                if (current == null) {
                    startRequest(host = host, showIfRequired = showIfRequired) to true
                } else {
                    current to ((current.showIfRequired == showIfRequired) && current.isHostAlive)
                }
            }
            if (canJoin) {
                request.result.await()
                return
            }

            // A distinct request needs its own result, but must wait for the active SDK operation.
            if (request.isHostAlive) {
                request.result.join()
            } else {
                val finished = withTimeoutOrNull(ConsentTimeoutConstants.STALE_REQUEST_WAIT_MS.milliseconds) {
                    request.result.join()
                    true
                } ?: false
                if (!finished) {
                    throw ConsentException(
                        reason = ConsentException.Reason.REQUEST_FAILED,
                        message = "The previous consent request has not completed.",
                    )
                }
            }
        }
    }

    /**
     * Starts a shared UMP round trip in [requestScope] and publishes its outcome through
     * [InFlightConsentRequest.result], so a caller that stops waiting never cancels it for the
     * others. A round trip cancelled with its scope (including when [requestScope] was already
     * cancelled) ends as [ConsentException.Reason.REQUEST_FAILED].
     *
     * Clearing [inFlightRequest] happens only under [requestMutex] when the round trip ends. A
     * completed request that is still published is ignored by the next caller, so nothing outside
     * the mutex can clobber a newer request.
     *
     * The caller must hold [requestMutex].
     */
    private fun startRequest(
        host: ConsentHost,
        showIfRequired: Boolean,
    ): InFlightConsentRequest {
        val request = InFlightConsentRequest(
            hostRef = WeakReference(host),
            showIfRequired = showIfRequired,
            result = CompletableDeferred(),
        )
        inFlightRequest = request

        val job = requestScope.launch {
            try {
                remote.requestConsent(host = host, showIfRequired = showIfRequired)
                request.result.complete(Unit)
            } catch (cancellation: CancellationException) {
                request.result.completeExceptionally(
                    ConsentException(
                        reason = ConsentException.Reason.REQUEST_FAILED,
                        message = "Consent round trip was cancelled before UMP answered.",
                        cause = cancellation,
                    ),
                )
                throw cancellation
            } catch (throwable: Throwable) {
                request.result.completeExceptionally(throwable)
            } finally {
                withContext(NonCancellable) {
                    requestMutex.withLock {
                        if (inFlightRequest === request) {
                            inFlightRequest = null
                        }
                    }
                }
            }
        }
        job.invokeOnCompletion { cause ->
            if (!request.result.isCompleted) {
                request.result.completeExceptionally(
                    ConsentException(
                        reason = ConsentException.Reason.REQUEST_FAILED,
                        message = "Consent round trip was cancelled before UMP answered.",
                        cause = cause,
                    ),
                )
            }
        }

        return request
    }

    override fun close() {
        if (ownsScope) {
            requestScope.cancel()
        }
    }

    /** A consent round trip that later callers can attach to while its host is alive. */
    private class InFlightConsentRequest(
        private val hostRef: WeakReference<ConsentHost>,
        val showIfRequired: Boolean,
        val result: CompletableDeferred<Unit>,
    ) {
        val isHostAlive: Boolean
            get() = hostRef.get()?.activity?.isAvailable == true
    }

    override suspend fun applyInitialConsent() {
        diagnostics.logBreadcrumb(message = "Applying initial consent")
        val settings = readPersistedSettings()
        applyConsentSettings(settings)
    }

    override suspend fun applyConsentSettings(settings: ConsentSettings) {
        diagnostics.logBreadcrumb(
            message = "Consent settings applied",
            attributes = mapOf(
                "usageAndDiagnostics" to settings.usageAndDiagnostics.toString(),
                "analyticsConsent" to settings.analyticsConsent.toString(),
                "adStorageConsent" to settings.adStorageConsent.toString(),
                "adUserDataConsent" to settings.adUserDataConsent.toString(),
                "adPersonalizationConsent" to settings.adPersonalizationConsent.toString(),
            ),
        )
        collection.updateConsent(
            analyticsGranted = settings.analyticsConsent,
            adStorageGranted = settings.adStorageConsent,
            adUserDataGranted = settings.adUserDataConsent,
            adPersonalizationGranted = settings.adPersonalizationConsent,
        )
        collection.setAnalyticsEnabled(settings.usageAndDiagnostics)
        collection.setCrashlyticsEnabled(settings.usageAndDiagnostics)
        collection.setPerformanceEnabled(settings.usageAndDiagnostics)
    }

    /** Reads every choice from one Preferences emission. Unset choices are granted in release only. */
    private suspend fun readPersistedSettings(): ConsentSettings = storageCall {
        local.settings(default = buildInfo.grantsUnsetConsent).first()
    }
}
