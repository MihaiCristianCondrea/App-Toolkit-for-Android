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
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.findActivity
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects.ActivityLifecycleEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.analytics.logInAppUpdate
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.compositions.LocalInAppUpdateRepository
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
        // Play Core reports cancellation or failure through the next resume's update check.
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
                attributes = mapOf(REASON_KEY to "already_settled_this_session"),
            )
            session.isUpdateFlowActive.value = false
            return@ActivityLifecycleEffect
        }
        if (activeJobHolder.job?.isActive == true) {
            return@ActivityLifecycleEffect
        }

        // Mark active synchronously during ON_RESUME so sibling review effects defer before running.
        session.isUpdateFlowActive.value = true
        val hostAttributes = mapOf(HOST_KEY to activity::class.java.name)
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
                        attributes = hostAttributes + (OUTCOME_KEY to result::class.java.simpleName),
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
                        OPERATION_KEY to OPERATION_NAME,
                        HOST_KEY to activity::class.java.name,
                    ),
                )
                telemetry.logBreadcrumb(
                    message = "update_request_failed",
                    attributes = hostAttributes + (ERROR_KEY to error::class.java.simpleName),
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
            key = InAppUpdateSession.VIEW_MODEL_KEY,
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
            key = InAppUpdateSession.VIEW_MODEL_KEY,
        ) {
            InAppUpdateSession()
        }
    } else {
        remember { InAppUpdateSession() }
    }
}

internal class InAppUpdateSession : ViewModel() {
    var isSettledForSession: Boolean = false
    val isUpdateFlowActive: MutableState<Boolean> = mutableStateOf(value = false)

    companion object {
        const val VIEW_MODEL_KEY: String =
            "com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.InAppUpdateSession"
    }
}

private class UpdateJobHolder {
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

private const val OPERATION_NAME: String = "requestInAppUpdate"
private const val OPERATION_KEY: String = "operation"
private const val HOST_KEY: String = "host"
private const val OUTCOME_KEY: String = "outcome"
private const val ERROR_KEY: String = "error"
private const val REASON_KEY: String = "reason"
