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
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.exceptions.ConsentException
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.models.ConsentHost
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * UMP-backed implementation of [ConsentRemoteDataSource].
 *
 * A round trip runs UMP's two steps in order on the main thread: it updates the consent
 * information, then shows the consent form through `loadAndShowConsentFormIfRequired`, which
 * shows it only when UMP requires consent, or the privacy options form through
 * `showPrivacyOptionsForm`, Google's form for changing choices later. UMP answers each step
 * through one callback, including when no form is needed or a form fails to load or show.
 *
 * The steps run in one coroutine, so cancelling it stops the round trip at its current step: a UMP
 * answer that arrives afterwards is ignored and shows no form. UMP itself cannot be cancelled. No
 * step is time-limited; a caller that cannot wait sets its own timeout, and its cancellation
 * reaches it unchanged.
 *
 * [canRequestAds] and [isPrivacyOptionsRequired] follow UMP, as Google recommends: read right after
 * the update is asked for, when UMP already answers from consent obtained in an earlier session,
 * and again once the update and the form have ended, failures included, since UMP then keeps that
 * earlier consent. Both are false until this process asks UMP for an update.
 *
 * Callers go through
 * [ConsentRepository][com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.repositories.ConsentRepository],
 * which never runs two round trips at once: overlapping UMP requests lead to the SDK crash that
 * [ConsentSdkCrashGuard][com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.startup.ConsentSdkCrashGuard]
 * contains.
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

    private val canRequestAdsState = MutableStateFlow(value = false)
    override val canRequestAds: StateFlow<Boolean> = canRequestAdsState.asStateFlow()

    private val privacyOptionsRequiredState = MutableStateFlow(value = false)
    override val isPrivacyOptionsRequired: StateFlow<Boolean> = privacyOptionsRequiredState.asStateFlow()

    override suspend fun requestConsent(
        host: ConsentHost,
        showIfRequired: Boolean,
    ) {
        val parameters: ConsentRequestParameters = buildRequestParameters()
        withContext(dispatchers.main) {
            if (!host.activity.isAvailable) {
                throw consentFailure(
                    reason = ConsentException.Reason.HOST_UNAVAILABLE,
                    message = "Consent host is finishing, destroyed, or changing configurations.",
                )
            }

            val consentInfo: ConsentInformation = try {
                UserMessagingPlatform.getConsentInformation(host.activity)
            } catch (exception: Exception) {
                throw consentFailure(
                    reason = ConsentException.Reason.REQUEST_FAILED,
                    message = "Failed to request consent info.",
                    cause = exception,
                )
            }
            try {
                val updateError: FormError? = awaitUmp(
                    reason = ConsentException.Reason.REQUEST_FAILED,
                    step = "request consent info",
                ) { answer ->
                    consentInfo.requestConsentInfoUpdate(
                        host.activity,
                        parameters,
                        { answer(null) },
                    ) { error: FormError -> answer(error) }
                    publishConsentState(consentInfo = consentInfo)
                }
                if (updateError != null) {
                    throw consentFailure(
                        reason = ConsentException.Reason.REQUEST_FAILED,
                        message = "Failed to request consent info: ${updateError.message}",
                    )
                }

                if (!host.activity.isAvailableAt(minimumState = Lifecycle.State.STARTED)) {
                    throw consentFailure(
                        reason = ConsentException.Reason.HOST_UNAVAILABLE,
                        message = "Consent host is no longer able to show a form.",
                    )
                }
                val formError: FormError? = awaitUmp(
                    reason = ConsentException.Reason.FORM_FAILED,
                    step = "show the consent form",
                ) { answer ->
                    if (showIfRequired) {
                        UserMessagingPlatform.loadAndShowConsentFormIfRequired(host.activity) { error -> answer(error) }
                    } else {
                        UserMessagingPlatform.showPrivacyOptionsForm(host.activity) { error -> answer(error) }
                    }
                }
                if (formError != null) {
                    throw consentFailure(
                        reason = ConsentException.Reason.FORM_FAILED,
                        message = "Consent form error: ${formError.message}",
                    )
                }
            } finally {
                publishConsentState(consentInfo = consentInfo)
            }
        }
    }

    /**
     * Publishes what UMP says now into [canRequestAds] and [isPrivacyOptionsRequired]. A value UMP
     * cannot give keeps the last one, so reading never fails a round trip.
     */
    private fun publishConsentState(consentInfo: ConsentInformation) {
        runCatching { consentInfo.canRequestAds() }.onSuccess { canRequestAdsState.value = it }
        runCatching {
            consentInfo.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        }.onSuccess { privacyOptionsRequiredState.value = it }
    }

    /**
     * Runs one UMP [call] and suspends until UMP answers through the callback [call] receives.
     *
     * Only the first answer counts: UMP has delivered duplicate callbacks, and resuming twice
     * throws. An answer after the caller was cancelled is ignored.
     *
     * @param reason the failure reason when [call] throws instead of answering.
     * @param step what [call] does, for the failure message.
     * @return the [FormError] UMP answered with, or null when the step succeeded.
     * @throws ConsentException when [call] throws.
     */
    private suspend fun awaitUmp(
        reason: ConsentException.Reason,
        step: String,
        call: (answer: (FormError?) -> Unit) -> Unit,
    ): FormError? = suspendCancellableCoroutine { continuation ->
        val answered = AtomicBoolean(false)
        try {
            call { error ->
                if (answered.compareAndSet(false, true) && continuation.isActive) {
                    continuation.resume(error)
                }
            }
        } catch (exception: Exception) {
            if (answered.compareAndSet(false, true)) {
                continuation.resumeWithException(
                    consentFailure(reason = reason, message = "Failed to $step.", cause = exception),
                )
            }
        }
    }

    /**
     * Logs [message], as a warning for [ConsentException.Reason.HOST_UNAVAILABLE], which a later
     * resume recovers from, and as an error otherwise.
     *
     * @return the [ConsentException] to throw.
     */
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
