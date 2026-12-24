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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.effects

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.findActivity
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects.ActivityLifecycleEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.analytics.logInAppUpdate
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.compositions.LocalInAppUpdateRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.constants.InAppUpdateConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.states.InAppUpdateSession
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.states.UpdateJobHolder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch

/**
 * Checks Google Play for an immediate in-app update whenever the host Activity resumes, until Play
 * returns a settled answer for the current session.
 *
 * Reads [LocalInAppUpdateRepository] and [LocalTelemetry]. When [LocalInAppUpdateRepository] is
 * null or no host Activity is present, such as in previews or tests without the update integration,
 * this effect returns without side effects.
 *
 * Session settlement state survives configuration changes through the current `ViewModelStoreOwner`
 * without retaining an Activity or launcher reference. [InAppUpdateResult.Started] and
 * [InAppUpdateResult.HostUnavailable] leave the session unsettled so interrupted immediate updates
 * and temporarily unavailable hosts are checked again on the next resume. [InAppUpdateResult.NotAvailable],
 * [InAppUpdateResult.NotAllowed], [InAppUpdateResult.Failed], and unexpected failures settle the
 * session. Obsolete in-flight queries are cancelled when the Activity pauses or leaves composition.
 *
 * Play Core reports cancellation or failure through the next resume's update check.
 *
 * An update is marked active synchronously during `ON_RESUME`, so sibling review effects defer
 * before running.
 */
@Composable
fun InAppUpdateEffect() {
    val repository = LocalInAppUpdateRepository.current ?: return
    val telemetry = LocalTelemetry.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() } ?: return
    val session = rememberInAppUpdateSession()
    val coroutineScope = rememberCoroutineScope()
    val activeJobHolder = remember(activity) { UpdateJobHolder() }

    val updateResultLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { _ ->
    }

    DisposableEffect(activity, session) {
        onDispose {
            activeJobHolder.cancel()
            if (!activity.isChangingConfigurations) {
                session.isUpdateFlowActive.value = false
            }
        }
    }

    ActivityLifecycleEffect(lifecycleEvent = Lifecycle.Event.ON_PAUSE) {
        activeJobHolder.cancel()
    }

    ActivityLifecycleEffect(lifecycleEvent = Lifecycle.Event.ON_RESUME) {
        if (session.isSettledForSession) {
            telemetry.logBreadcrumb(
                message = "update_request_skipped",
                attributes = mapOf(InAppUpdateConstants.REASON_KEY to "already_settled_this_session"),
            )
            session.isUpdateFlowActive.value = false
            return@ActivityLifecycleEffect
        }
        if (activeJobHolder.job?.isActive == true) {
            return@ActivityLifecycleEffect
        }

        session.isUpdateFlowActive.value = true
        val hostAttributes = mapOf(InAppUpdateConstants.HOST_KEY to activity::class.java.name)
        activeJobHolder.job = coroutineScope.launch {
            var keepFlowActive = false
            telemetry.logBreadcrumb(
                message = "update_request_started",
                attributes = hostAttributes,
            )
            try {
                repository.requestUpdate(
                    host = InAppUpdateHost(
                        activity = activity,
                        updateResultLauncher = updateResultLauncher,
                    ),
                ).collect { result ->
                    telemetry.logInAppUpdate(result = result)
                    telemetry.logBreadcrumb(
                        message = "update_result",
                        attributes = hostAttributes + (InAppUpdateConstants.OUTCOME_KEY to result::class.java.simpleName),
                    )
                    when (result) {
                        InAppUpdateResult.Started -> {
                            session.isSettledForSession = false
                            keepFlowActive = true
                            session.isUpdateFlowActive.value = true
                        }

                        InAppUpdateResult.HostUnavailable -> {
                            session.isSettledForSession = false
                            keepFlowActive = false
                            session.isUpdateFlowActive.value = false
                        }

                        InAppUpdateResult.Failed,
                        InAppUpdateResult.NotAvailable,
                        InAppUpdateResult.NotAllowed,
                        -> {
                            session.isSettledForSession = true
                            keepFlowActive = false
                            session.isUpdateFlowActive.value = false
                        }
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Throwable) {
                session.isSettledForSession = true
                keepFlowActive = false
                telemetry.recordNonFatal(
                    throwable = error,
                    attributes = mapOf(
                        InAppUpdateConstants.OPERATION_KEY to InAppUpdateConstants.OPERATION_NAME,
                        InAppUpdateConstants.HOST_KEY to activity::class.java.name,
                    ),
                )
                telemetry.logBreadcrumb(
                    message = "update_request_failed",
                    attributes = hostAttributes + (InAppUpdateConstants.ERROR_KEY to error::class.java.simpleName),
                )
            } finally {
                if (!keepFlowActive) {
                    session.isUpdateFlowActive.value = false
                }
                activeJobHolder.clearIf(job = currentCoroutineContext()[Job])
            }
        }
    }
}

/**
 * Observes whether [InAppUpdateEffect] is currently checking for an update or running an immediate
 * update flow in the current `ViewModelStoreOwner` session.
 *
 * Returns a state whose value is false when no update flow is active or when no
 * `ViewModelStoreOwner` is available, such as in previews.
 */
@Composable
fun rememberIsInAppUpdateActiveState(): State<Boolean> {
    val owner = LocalViewModelStoreOwner.current
    return if (owner != null) {
        val session: InAppUpdateSession = viewModel(
            viewModelStoreOwner = owner,
            key = InAppUpdateConstants.VIEW_MODEL_KEY,
        ) {
            InAppUpdateSession()
        }
        session.isUpdateFlowActive
    } else {
        remember { mutableStateOf(value = false) }
    }
}

@Composable
private fun rememberInAppUpdateSession(): InAppUpdateSession {
    val owner = LocalViewModelStoreOwner.current
    return if (owner != null) {
        viewModel(
            viewModelStoreOwner = owner,
            key = InAppUpdateConstants.VIEW_MODEL_KEY,
        ) {
            InAppUpdateSession()
        }
    } else {
        remember { InAppUpdateSession() }
    }
}
