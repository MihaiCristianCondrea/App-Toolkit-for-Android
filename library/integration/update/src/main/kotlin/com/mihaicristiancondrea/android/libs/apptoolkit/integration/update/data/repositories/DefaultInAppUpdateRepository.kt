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
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailableAt
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive

/**
 * Data-layer implementation for Play Core in-app updates.
 *
 * Play Core listeners cannot be removed, so results that arrive after coroutine cancellation are
 * ignored. Because an active coroutine does not guarantee that its host activity is still alive,
 * this repository validates [isAvailable] before querying Play Core and after the asynchronous
 * response arrives, and requires [Lifecycle.State.RESUMED] via [isAvailableAt] immediately before
 * launching or resuming an immediate update flow. Activity availability failures emit
 * [InAppUpdateResult.HostUnavailable], while Play Core and launch failures emit
 * [InAppUpdateResult.Failed].
 */
class DefaultInAppUpdateRepository : InAppUpdateRepository {
    override fun requestUpdate(host: InAppUpdateHost): Flow<InAppUpdateResult> = callbackFlow {
        if (!host.activity.isAvailable) {
            trySend(element = InAppUpdateResult.HostUnavailable)
            close()
            return@callbackFlow
        }

        val appUpdateManager = AppUpdateManagerFactory.create(host.activity)

        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { appUpdateInfo ->
                if (!isActive) return@addOnSuccessListener
                if (!host.activity.isAvailable) {
                    trySend(element = InAppUpdateResult.HostUnavailable)
                    close()
                    return@addOnSuccessListener
                }

                val updateAvailability = appUpdateInfo.updateAvailability()
                val isImmediateAllowed =
                    appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)

                when (updateAvailability) {
                    UpdateAvailability.UPDATE_AVAILABLE,
                    UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS,
                    -> {
                        if (!isImmediateAllowed) {
                            trySend(element = InAppUpdateResult.NotAllowed)
                        } else if (!host.activity.isAvailableAt(minimumState = Lifecycle.State.RESUMED)) {
                            trySend(element = InAppUpdateResult.HostUnavailable)
                        } else {
                            val updateOptions =
                                AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                            val started = runCatching {
                                appUpdateManager.startUpdateFlowForResult(
                                    appUpdateInfo,
                                    host.updateResultLauncher,
                                    updateOptions,
                                )
                            }.getOrDefault(defaultValue = false)
                            trySend(
                                element = if (started) {
                                    InAppUpdateResult.Started
                                } else {
                                    InAppUpdateResult.Failed
                                },
                            )
                        }
                    }

                    else -> trySend(element = InAppUpdateResult.NotAvailable)
                }
                close()
            }
            .addOnFailureListener {
                if (!isActive) return@addOnFailureListener
                trySend(element = InAppUpdateResult.Failed)
                close()
            }

        awaitClose()
    }
}

