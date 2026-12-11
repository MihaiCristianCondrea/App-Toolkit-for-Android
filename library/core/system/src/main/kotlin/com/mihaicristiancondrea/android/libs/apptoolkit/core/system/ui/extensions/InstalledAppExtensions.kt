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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.extensions

import android.content.Context
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.startActivitySafely
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.InstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.validators.isValidPackageName
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.models.AppLaunchResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Launches the installed app identified by [packageName] without showing platform UI on failure.
 *
 * Uses the API 33+ launch token from [installedApps] when available, then falls back to the
 * standard launcher intent. Package lookups stay on [installedApps]'s IO dispatcher, while the
 * activity start runs on [mainDispatcher]. Callers decide how to react to
 * [AppLaunchResult.NotInstalled] or [AppLaunchResult.Failed] (for example, opening Google Play or
 * showing a message).
 */
suspend fun Context.openInstalledApp(
    installedApps: InstalledAppsRepository,
    packageName: String,
    mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
): AppLaunchResult {
    if (!packageName.isValidPackageName()) return AppLaunchResult.NotInstalled

    var senderFailure: Throwable? = null
    val launchSender = installedApps.getLaunchIntentSender(packageName)
    if (launchSender != null) {
        val launched = withContext(mainDispatcher) {
            try {
                startIntentSender(launchSender, null, 0, 0, 0)
                true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (throwable: Throwable) {
                senderFailure = throwable
                false
            }
        }
        if (launched) return AppLaunchResult.Launched
    }

    val launchIntent = installedApps.getLaunchIntent(packageName)
        ?: return senderFailure?.let(AppLaunchResult::Failed) ?: AppLaunchResult.NotInstalled

    return withContext(mainDispatcher) {
        var launchFailure: Throwable? = null
        val started = startActivitySafely(
            intent = launchIntent,
            onFailure = { launchFailure = it },
        )
        if (started) {
            AppLaunchResult.Launched
        } else {
            val cause = launchFailure ?: senderFailure ?: IllegalStateException("Failed to launch $packageName")
            if (cause is CancellationException) throw cause
            AppLaunchResult.Failed(cause)
        }
    }
}
