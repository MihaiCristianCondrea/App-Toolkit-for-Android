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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.local.InstalledAppsLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.models.AppInstallInfo

/** Exposes the system's installed-package queries. */
class DefaultInstalledAppsRepository(
    context: Context,
    dispatchers: DispatcherProvider,
) : InstalledAppsRepository {
    private val source = InstalledAppsLocalDataSource(context = context, dispatchers = dispatchers)

    override suspend fun isInstalled(packageName: String): Boolean = source.isInstalled(packageName)

    override suspend fun getInstalledPackages(packageNames: Collection<String>): Set<String> =
        source.getInstalledPackages(packageNames)

    override suspend fun getInstallInfo(packageName: String): AppInstallInfo = source.getInstallInfo(packageName)

    override suspend fun getLaunchIntent(packageName: String): Intent? = source.getLaunchIntent(packageName)

    override suspend fun getLaunchIntentSender(packageName: String): IntentSender? =
        source.getLaunchIntentSender(packageName)
}
