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
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.models.InAppUpdateHost

/**
 * Remote boundary over Google Play Core's `AppUpdateManager`.
 *
 * Owns SDK client creation, cancellable `appUpdateInfo` queries with single-resume callback
 * protection, and immediate update flow launches.
 */
internal interface InAppUpdateRemoteDataSource {

    /**
     * Queries Play Core for the current [AppUpdateInfo] associated with [activity].
     *
     * Late SDK callbacks arriving after coroutine cancellation are ignored.
     */
    suspend fun requestUpdateInfo(activity: Activity): AppUpdateInfo

    /**
     * Launches an immediate Play update flow for [updateInfo] through [host].
     *
     * Returns `true` when Play accepts the launch request, or `false` if launching fails.
     */
    fun startImmediateUpdate(
        host: InAppUpdateHost,
        updateInfo: AppUpdateInfo,
    ): Boolean
}
