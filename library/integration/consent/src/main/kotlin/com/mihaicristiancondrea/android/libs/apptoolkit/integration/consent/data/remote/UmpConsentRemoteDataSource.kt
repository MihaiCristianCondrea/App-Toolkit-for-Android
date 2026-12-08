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
package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.remote

import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.ump.ConsentForm
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.StandardDispatchers
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.constants.AdMobAppIdConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailableAt
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local.AdMobAppIdDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.constants.ConsentLogTags
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.constants.ConsentTimeoutConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.exceptions.ConsentException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull

/**
 * UMP-backed implementation of [ConsentRemoteDataSource].
 *
 * A round trip runs UMP's steps one at a time: update the consent information, then, when a form is
 * due, load it and show it. Each step ends once: with UMP's answer, or with a [ConsentException]
 * whose reason says which step failed. A form dismissed with a [FormError] is a failure, not a
 * success.
 *
 * Waiting is bounded where nobody interacts with the app: the update and the form load end with a
 * failure after [ConsentTimeoutConstants.INFO_UPDATE_TIMEOUT_MS] and
 * [ConsentTimeoutConstants.FORM_LOAD_TIMEOUT_MS]. A shown form waits as long as the person needs,
 * and ends if its activity is destroyed, since the form goes with it.
 *
 * UMP cannot be cancelled. A step the caller stopped waiting for, through a timeout or
 * cancellation, keeps running inside UMP: its late answer is ignored and has no effect, so it never
 * shows an obsolete form or completes a newer request. Overlapping UMP operations crash the SDK, so
 * a new round trip starts only once UMP has answered the earlier step, waiting at most
 * [ConsentTimeoutConstants.PREVIOUS_CALL_WAIT_MS]. A failure or a timeout never grants consent.
 *
 * @param adMobAppIdDataSource resolves the *host* app's AdMob application id. Passing a foreign id to
 * UMP produces consent requests against a publisher account that does not own the running app,
 * which is the failure mode that precedes the SDK's metrics-ping crash.
 * @param dispatchers supplies the main dispatcher required by UMP entry points.
 */
class UmpConsentRemoteDataSource(
    private val adMobAppIdDataSource: AdMobAppIdDataSource,
    private val dispatchers: DispatcherProvider = StandardDispatchers(),
) : ConsentRemoteDataSource {

    /** Completes when UMP answers the step in progress; null once it has. */
    private val outstandingCall = AtomicReference<CompletableDeferred<Unit>?>(null)

    override suspend fun requestConsent(
        host: ConsentHost,
        showIfRequired: Boolean,
    ) {
        val parameters = buildRequestParameters()
        withContext(dispatchers.main) {
            awaitPreviousCall()
            if (!host.activity.isAvailable) {
                throw consentFailure(
                    reason = ConsentException.Reason.HOST_UNAVAILABLE,
                    message = "Consent host is finishing, destroyed, or changing configurations.",
                )
            }

            val consentInfo: ConsentInformation = updateConsentInformation(host = host, parameters = parameters)
            // What loadAndShowConsentFormIfRequired does in one call, in steps, so that loading the
            // form is bounded and only the shown form waits for the person.
            if (showIfRequired && consentInfo.consentStatus != ConsentInformation.ConsentStatus.REQUIRED) {
                return@withContext
            }

            requireShowable(host = host, message = "Consent host is no longer able to show a form.")
            val consentForm: ConsentForm = loadConsentForm(host = host)
            requireShowable(host = host, message = "Consent form loaded after the host stopped; not showing.")
            showConsentForm(host = host, consentForm = consentForm)
        }
    }

    /** Waits for UMP to answer a step an earlier round trip stopped waiting for. */
    private suspend fun awaitPreviousCall() {
        val previous: CompletableDeferred<Unit> = outstandingCall.get() ?: return
        val answered: Boolean = withTimeoutOrNull(ConsentTimeoutConstants.PREVIOUS_CALL_WAIT_MS.milliseconds) {
            previous.await()
            true
        } ?: false
        if (!answered) {
            throw consentFailure(
                reason = ConsentException.Reason.REQUEST_FAILED,
                message = "UMP has not answered an earlier consent request; not starting another.",
            )
        }
    }

    private suspend fun updateConsentInformation(
        host: ConsentHost,
        parameters: ConsentRequestParameters,
    ): ConsentInformation {
        val consentInfo: ConsentInformation = try {
            UserMessagingPlatform.getConsentInformation(host.activity)
        } catch (exception: Exception) {
            throw consentFailure(
                reason = ConsentException.Reason.REQUEST_FAILED,
                message = "Failed to request consent info.",
                cause = exception,
            )
        }
        val requestError: FormError? = awaitUmp(
            step = "update the consent information",
            reason = ConsentException.Reason.REQUEST_FAILED,
            timeoutMillis = ConsentTimeoutConstants.INFO_UPDATE_TIMEOUT_MS,
        ) { answer ->
            consentInfo.requestConsentInfoUpdate(
                host.activity,
                parameters,
                { answer(null) },
            ) { error: FormError -> answer(error) }
        }
        if (requestError != null) {
            throw consentFailure(
                reason = ConsentException.Reason.REQUEST_FAILED,
                message = "Failed to request consent info: ${requestError.message}",
            )
        }
        return consentInfo
    }

    private suspend fun loadConsentForm(host: ConsentHost): ConsentForm {
        var loadError: FormError? = null
        val consentForm: ConsentForm? = awaitUmp(
            step = "load the consent form",
            reason = ConsentException.Reason.FORM_FAILED,
            timeoutMillis = ConsentTimeoutConstants.FORM_LOAD_TIMEOUT_MS,
        ) { answer ->
            UserMessagingPlatform.loadConsentForm(
                host.activity,
                { form: ConsentForm -> answer(form) },
            ) { error: FormError ->
                loadError = error
                answer(null)
            }
        }
        return consentForm ?: throw consentFailure(
            reason = ConsentException.Reason.FORM_FAILED,
            message = "Failed to load consent form: ${loadError?.message}",
        )
    }

    /** Shows [consentForm] and waits, unbounded, for the person to dismiss it. */
    private suspend fun showConsentForm(host: ConsentHost, consentForm: ConsentForm) {
        val dismissError: FormError? = awaitUmp(
            step = "show the consent form",
            reason = ConsentException.Reason.FORM_FAILED,
            timeoutMillis = null,
            endsWithHost = host,
        ) { answer ->
            consentForm.show(host.activity) { error: FormError? -> answer(error) }
        }
        if (dismissError != null) {
            throw consentFailure(
                reason = ConsentException.Reason.FORM_FAILED,
                message = "Consent form error: ${dismissError.message}",
            )
        }
    }

    /**
     * Runs one UMP [call] and returns the first answer it passes to `answer`; later answers are
     * ignored. A call that throws fails with [reason]. With [timeoutMillis], a call that has not
     * answered by then fails with [reason]. With [endsWithHost], the call fails with
     * [ConsentException.Reason.HOST_UNAVAILABLE] when that host's activity is destroyed.
     *
     * Until UMP answers, the call is [outstandingCall], whether or not anyone still waits for it.
     */
    private suspend fun <T> awaitUmp(
        step: String,
        reason: ConsentException.Reason,
        timeoutMillis: Long?,
        endsWithHost: ConsentHost? = null,
        call: (answer: (T) -> Unit) -> Unit,
    ): T {
        if (timeoutMillis == null) {
            return awaitUmpAnswer(step = step, reason = reason, endsWithHost = endsWithHost, call = call)
        }
        return try {
            withTimeout(timeoutMillis.milliseconds) {
                awaitUmpAnswer(step = step, reason = reason, endsWithHost = endsWithHost, call = call)
            }
        } catch (timeout: TimeoutCancellationException) {
            throw consentFailure(
                reason = reason,
                message = "UMP did not answer within $timeoutMillis ms when asked to $step.",
                cause = timeout,
            )
        }
    }

    private suspend fun <T> awaitUmpAnswer(
        step: String,
        reason: ConsentException.Reason,
        endsWithHost: ConsentHost?,
        call: (answer: (T) -> Unit) -> Unit,
    ): T {
        val outstanding = CompletableDeferred<Unit>()
        outstandingCall.set(outstanding)
        val settled = AtomicBoolean(false)
        fun settle(): Boolean {
            if (!settled.compareAndSet(false, true)) return false
            outstanding.complete(Unit)
            outstandingCall.compareAndSet(outstanding, null)
            return true
        }

        var hostDestroyed: (() -> Unit)? = null
        val lifecycle: Lifecycle? = (endsWithHost?.activity as? LifecycleOwner)?.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) hostDestroyed?.invoke()
        }
        lifecycle?.addObserver(observer)
        try {
            return suspendCancellableCoroutine { continuation ->
                hostDestroyed = {
                    // The form goes with its activity, so this step is over for UMP too.
                    if (settle()) {
                        continuation.resumeWithException(
                            consentFailure(
                                reason = ConsentException.Reason.HOST_UNAVAILABLE,
                                message = "Consent host was destroyed while the form was showing.",
                            ),
                        )
                    }
                }
                try {
                    call { value ->
                        if (settle() && continuation.isActive) continuation.resume(value)
                    }
                } catch (exception: Exception) {
                    if (settle()) {
                        continuation.resumeWithException(
                            consentFailure(reason = reason, message = "Failed to $step.", cause = exception),
                        )
                    }
                }
            }
        } finally {
            hostDestroyed = null
            lifecycle?.removeObserver(observer)
        }
    }

    /** Throws [ConsentException.Reason.HOST_UNAVAILABLE] unless [host] can show a form now. */
    private fun requireShowable(host: ConsentHost, message: String) {
        if (!host.activity.isAvailableAt(minimumState = Lifecycle.State.STARTED)) {
            throw consentFailure(reason = ConsentException.Reason.HOST_UNAVAILABLE, message = message)
        }
    }

    /** Logs [message] and returns it as a [ConsentException]. */
    private fun consentFailure(
        reason: ConsentException.Reason,
        message: String,
        cause: Throwable? = null,
    ): ConsentException {
        if (reason == ConsentException.Reason.HOST_UNAVAILABLE) {
            Log.w(ConsentLogTags.CONSENT, message, cause)
        } else {
            Log.e(ConsentLogTags.CONSENT, message, cause)
        }
        return ConsentException(reason = reason, message = message, cause = cause)
    }

    /**
     * Builds the request parameters for UMP with the host app's AdMob id from its manifest, the
     * value the Google Mobile Ads SDK reads. Without a valid id, `setAdMobAppId` is skipped rather
     * than falling back to a library constant.
     */
    private suspend fun buildRequestParameters(): ConsentRequestParameters {
        val builder = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)

        val appId: String? = adMobAppIdDataSource.adMobAppId()
        if (appId != null) {
            builder.setAdMobAppId(appId)
        } else {
            Log.w(
                ConsentLogTags.CONSENT,
                "Requesting consent without an AdMob app id: the host app declares no valid " +
                        "${AdMobAppIdConstants.MANIFEST_METADATA_KEY} meta-data."
            )
        }

        return builder.build()
    }
}
