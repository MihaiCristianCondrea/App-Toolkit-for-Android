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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.gms.data.repositories

import android.content.Context
import android.content.pm.PackageManager
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.extensions.getPackageInfoCompat
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.mappers.toAppVersionMetadata
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.gms.data.constants.GooglePlayServicesConstants
import kotlinx.coroutines.withContext

/**
 * [GooglePlayServicesRepository] backed by Android's [PackageManager].
 *
 * Retains the application [PackageManager] rather than an activity context and performs package
 * lookups on [DispatcherProvider.io].
 */
class DefaultGooglePlayServicesRepository(
    context: Context,
    private val dispatchers: DispatcherProvider,
) : GooglePlayServicesRepository {
    private val packageManager = context.applicationContext.packageManager

    override suspend fun getVersion(): String? = withContext(dispatchers.io) {
        val metadata = try {
            packageManager.getPackageInfoCompat(GooglePlayServicesConstants.PACKAGE_NAME).toAppVersionMetadata()
        } catch (_: PackageManager.NameNotFoundException) {
            return@withContext null
        }
        metadata.versionName?.takeIf(String::isNotBlank) ?: metadata.versionCode.toString()
    }
}
