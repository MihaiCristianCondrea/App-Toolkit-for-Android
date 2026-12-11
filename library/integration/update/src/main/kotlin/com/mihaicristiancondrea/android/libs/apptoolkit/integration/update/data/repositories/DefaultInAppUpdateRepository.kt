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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories

import androidx.lifecycle.Lifecycle
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailableAt
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote.DefaultInAppUpdateRemoteDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote.InAppUpdateRemoteDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Coordinates Play Core in-app update eligibility checks, availability validation, and outcome
 * mapping over [InAppUpdateRemoteDataSource].
 *
 * Validates [isAvailable] before querying Play Core and after the asynchronous response arrives,
 * checks coroutine cancellation before proceeding, and requires [Lifecycle.State.RESUMED] via
 * [isAvailableAt] immediately before launching or resuming an immediate update flow. Activity
 * availability failures emit [InAppUpdateResult.HostUnavailable], while Play Core and launch
 * failures emit [InAppUpdateResult.Failed].
 */
class DefaultInAppUpdateRepository internal constructor(
    private val remoteDataSource: InAppUpdateRemoteDataSource,
) : InAppUpdateRepository {

    constructor() : this(
        remoteDataSource = DefaultInAppUpdateRemoteDataSource(),
    )

    override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> = flow {
        if (!host.activity.isAvailable) {
            emit(value = InAppUpdateResult.HostUnavailable)
            return@flow
        }

        val appUpdateInfo: AppUpdateInfo = try {
            remoteDataSource.requestUpdateInfo(activity = host.activity)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Throwable) {
            currentCoroutineContext().ensureActive()
            emit(value = InAppUpdateResult.Failed)
            return@flow
        }

        currentCoroutineContext().ensureActive()
        if (!host.activity.isAvailable) {
            emit(value = InAppUpdateResult.HostUnavailable)
            return@flow
        }

        val updateAvailability = appUpdateInfo.updateAvailability()
        val isImmediateAllowed = appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)

        val result: InAppUpdateResult = when (updateAvailability) {
            UpdateAvailability.UPDATE_AVAILABLE,
            UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS,
            -> when {
                !isImmediateAllowed -> InAppUpdateResult.NotAllowed

                !host.activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED) ->
                    InAppUpdateResult.HostUnavailable

                else -> {
                    currentCoroutineContext().ensureActive()
                    if (remoteDataSource.startImmediateUpdate(host = host, updateInfo = appUpdateInfo)) {
                        InAppUpdateResult.Started
                    } else {
                        InAppUpdateResult.Failed
                    }
                }
            }

            else -> InAppUpdateResult.NotAvailable
        }

        emit(value = result)
    }
}
