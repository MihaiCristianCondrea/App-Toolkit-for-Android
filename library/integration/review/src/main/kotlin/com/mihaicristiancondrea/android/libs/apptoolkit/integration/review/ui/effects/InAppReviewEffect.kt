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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailableAt
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.findActivity
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects.ActivityLifecycleEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects.LifecycleEventsEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.models.ReviewHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.domain.usecases.RequestInAppReviewUseCase
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.analytics.InAppReviewAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.analytics.logInAppReview
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.ui.compositions.LocalRequestInAppReview
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.effects.rememberIsInAppUpdateActiveState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch

/**
 * Requests an automatic Google Play in-app review once per session when [shouldRequest] is true,
 * the host Activity is valid and resumed, and no in-app update flow is active.
 *
 * Reads [LocalRequestInAppReview] and [LocalTelemetry]. When [LocalRequestInAppReview] is null or
 * no host Activity is present, such as in previews or tests without the review integration, this
 * effect returns without side effects.
 *
 * With the default `shouldRequest = true`, the effect preserves the existing session-based launch
 * behavior. When a host passes a contextual readiness flag (`shouldRequest = reviewReady`), the
 * effect reacts as soon as [shouldRequest] becomes true while the Activity is already resumed; in
 * that mode [RequestInAppReviewUseCase] counts meaningful-use sessions rather than ordinary
 * application launches while keeping its existing session threshold and persisted prompt history.
 *
 * The session guard survives configuration changes through the current `ViewModelStoreOwner`
 * without retaining an Activity reference. In-flight requests are not cancelled by `ON_PAUSE` (the
 * Play review overlay pauses the Activity while open), and are cancelled on `ON_STOP` or disposal.
 * If cancelled before completion, the session guard clears so a later resumed moment can retry.
 *
 * @param shouldRequest Whether the host considers this moment appropriate to request a review.
 */
@Composable
fun InAppReviewEffect(
    shouldRequest: Boolean = true,
) {
    val requestReview = LocalRequestInAppReview.current ?: return
    val telemetry = LocalTelemetry.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() } ?: return
    val lifecycleOwner = LocalLifecycleOwner.current
    val session = rememberInAppReviewSession()
    val isUpdateActiveState = rememberIsInAppUpdateActiveState()
    val isUpdateActive = isUpdateActiveState.value
    val coroutineScope = rememberCoroutineScope()
    val activeJobHolder = remember(activity) { ReviewJobHolder() }

    var isLifecycleResumed by remember(lifecycleOwner) {
        mutableStateOf(
            value = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED),
        )
    }

    LifecycleEventsEffect(
        Lifecycle.Event.ON_RESUME,
        Lifecycle.Event.ON_PAUSE,
        Lifecycle.Event.ON_STOP,
    ) { event ->
        when (event) {
            Lifecycle.Event.ON_RESUME -> isLifecycleResumed = true
            Lifecycle.Event.ON_PAUSE -> isLifecycleResumed = false
            Lifecycle.Event.ON_STOP -> {
                isLifecycleResumed = false
                activeJobHolder.cancel()
            }

            else -> Unit
        }
    }

    ActivityLifecycleEffect(lifecycleEvent = Lifecycle.Event.ON_STOP) {
        activeJobHolder.cancel()
    }

    DisposableEffect(activity) {
        onDispose {
            activeJobHolder.cancel()
        }
    }

    LaunchedEffect(activity, shouldRequest, isLifecycleResumed, isUpdateActive, requestReview) {
        if (!shouldRequest || !isLifecycleResumed || isUpdateActive || isUpdateActiveState.value) {
            return@LaunchedEffect
        }
        // Wait one frame so sibling lifecycle effects (such as InAppUpdateEffect) finish
        // registering and marking shared session state active regardless of sibling order.
        withFrameNanos { }
        if (isUpdateActiveState.value) return@LaunchedEffect
        if (session.hasRequestedReview) return@LaunchedEffect
        if (!activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) return@LaunchedEffect
        if (activeJobHolder.job?.isActive == true) return@LaunchedEffect

        session.hasRequestedReview = true
        val hostAttributes = mapOf(HOST_KEY to activity::class.java.name)
        activeJobHolder.job = coroutineScope.launch {
            var completed = false
            telemetry.logBreadcrumb(
                message = "review_request_started",
                attributes = hostAttributes,
            )
            try {
                val outcome = requestReview(host = ReviewHost(activity = activity))
                completed = true
                telemetry.logInAppReview(
                    trigger = InAppReviewAnalytics.Triggers.AUTOMATIC,
                    outcome = outcome,
                )
                telemetry.logBreadcrumb(
                    message = "review_outcome",
                    attributes = hostAttributes + (OUTCOME_KEY to outcome::class.java.simpleName),
                )
            } catch (cancellation: CancellationException) {
                if (!completed) {
                    session.hasRequestedReview = false
                }
                throw cancellation
            } catch (error: Throwable) {
                telemetry.recordNonFatal(
                    throwable = error,
                    attributes = mapOf(
                        OPERATION_KEY to OPERATION_NAME,
                        HOST_KEY to activity::class.java.name,
                    ),
                )
                telemetry.logBreadcrumb(
                    message = "review_request_failed",
                    attributes = hostAttributes + (ERROR_KEY to error::class.java.simpleName),
                )
            } finally {
                activeJobHolder.clearIf(job = currentCoroutineContext()[Job])
            }
        }
    }
}

@Composable
private fun rememberInAppReviewSession(): InAppReviewSession {
    val owner = LocalViewModelStoreOwner.current
    return if (owner != null) {
        viewModel(
            viewModelStoreOwner = owner,
            key = InAppReviewSession.VIEW_MODEL_KEY,
        ) {
            InAppReviewSession()
        }
    } else {
        remember { InAppReviewSession() }
    }
}

private class InAppReviewSession : ViewModel() {
    var hasRequestedReview: Boolean = false

    companion object {
        const val VIEW_MODEL_KEY: String =
            "com.mihaicristiancondrea.android.libs.apptoolkit.integration.review.InAppReviewSession"
    }
}

private class ReviewJobHolder {
    var job: Job? = null

    fun cancel() {
        job?.cancel()
        job = null
    }

    fun clearIf(job: Job?) {
        if (this.job === job) {
            this.job = null
        }
    }
}

private const val OPERATION_NAME: String = "requestReview"
private const val OPERATION_KEY: String = "operation"
private const val HOST_KEY: String = "host"
private const val OUTCOME_KEY: String = "outcome"
private const val ERROR_KEY: String = "error"
