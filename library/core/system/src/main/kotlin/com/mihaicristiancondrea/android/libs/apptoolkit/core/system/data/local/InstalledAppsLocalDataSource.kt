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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.local

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.os.Build
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.models.AppInstallInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.extensions.getVersionMetadata
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.extensions.hasPackageVisible
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext

/** Reads installed packages through PackageManager on the IO dispatcher. */
internal class InstalledAppsLocalDataSource(
    context: Context,
    private val dispatchers: DispatcherProvider,
) {
    private val appContext = context.applicationContext

    suspend fun isInstalled(packageName: String): Boolean = withContext(dispatchers.io) {
        packageName.isNotBlank() && appContext.packageManager.hasPackageVisible(packageName)
    }

    suspend fun getInstalledPackages(packageNames: Collection<String>): Set<String> =
        withContext(dispatchers.io) {
            packageNames
                .filter { it.isNotBlank() && appContext.packageManager.hasPackageVisible(it) }
                .toSet()
        }

    suspend fun getInstallInfo(packageName: String): AppInstallInfo {
        if (packageName.isBlank()) return AppInstallInfo(isInstalled = false, versionInfo = null)
        return withContext(dispatchers.io) {
            AppInstallInfo(
                isInstalled = appContext.packageManager.hasPackageVisible(packageName),
                versionInfo = appContext.packageManager.getVersionMetadata(packageName),
            )
        }
    }

    suspend fun getLaunchIntent(packageName: String): Intent? = withContext(dispatchers.io) {
        if (packageName.isBlank()) return@withContext null
        try {
            appContext.packageManager.getLaunchIntentForPackage(packageName)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getLaunchIntentSender(packageName: String): IntentSender? {
        if (packageName.isBlank() || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        return withContext(dispatchers.io) {
            try {
                appContext.packageManager.getLaunchIntentSenderForPackage(packageName)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
    }
}
