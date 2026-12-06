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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.remote

import android.app.Activity
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Default [InAppUpdateRemoteDataSource] backed by Google Play Core's [AppUpdateManager].
 *
 * Play Core task listeners cannot be removed, so each query guards its continuation with an
 * [AtomicBoolean] that accepts only the first completion and ignores late callbacks arriving
 * after coroutine cancellation.
 */
internal class DefaultInAppUpdateRemoteDataSource(
    private val appUpdateManagerFactory: (Activity) -> AppUpdateManager = AppUpdateManagerFactory::create,
) : InAppUpdateRemoteDataSource {

    override suspend fun requestUpdateInfo(activity: Activity): AppUpdateInfo =
        suspendCancellableCoroutine { continuation ->
            val completed = AtomicBoolean(false)
            continuation.invokeOnCancellation { completed.set(true) }

            val task = appUpdateManagerFactory(activity).appUpdateInfo
            task.addOnSuccessListener { appUpdateInfo ->
                if (completed.compareAndSet(false, true)) {
                    continuation.resume(appUpdateInfo)
                }
            }
            task.addOnFailureListener { exception ->
                if (completed.compareAndSet(false, true)) {
                    continuation.resumeWithException(exception)
                }
            }
            task.addOnCanceledListener {
                if (completed.compareAndSet(false, true)) {
                    continuation.cancel()
                }
            }
        }

    override fun startImmediateUpdate(
        host: InAppUpdateHost,
        updateInfo: AppUpdateInfo,
    ): Boolean {
        val updateOptions = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
        return runCatching {
            appUpdateManagerFactory(host.activity).startUpdateFlowForResult(
                updateInfo,
                host.updateResultLauncher,
                updateOptions,
            )
        }.getOrDefault(defaultValue = false)
    }
}
