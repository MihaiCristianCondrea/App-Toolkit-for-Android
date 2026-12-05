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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.effects

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import androidx.core.content.pm.PermissionInfoCompat
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.StartupPermissions
import kotlinx.coroutines.withContext

/** Filters the startup request against the installed manifest and the current platform. */
@Suppress("DEPRECATION") // The int-flags overload also runs below API 33.
internal suspend fun pendingStartupPermissions(
    context: Context,
    configuration: StartupPermissions,
    dispatchers: DispatcherProvider,
): List<String> {
    if (configuration.permissions.isEmpty()) return emptyList()

    return withContext(context = dispatchers.io) {
        val packageManager = context.packageManager
        val packageInfo = try {
            packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        } catch (_: PackageManager.NameNotFoundException) {
            return@withContext emptyList()
        }
        val declared = packageInfo.requestedPermissions ?: return@withContext emptyList()
        val flags = packageInfo.requestedPermissionsFlags

        configuration.permissions.filter { permission ->
            val index = declared.indexOf(permission)
            if (index < 0) return@filter false
            val permissionFlags = flags?.getOrNull(index) ?: 0
            if (permissionFlags and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0) {
                return@filter false
            }

            val permissionInfo = try {
                packageManager.getPermissionInfo(permission, 0)
            } catch (_: PackageManager.NameNotFoundException) {
                return@filter false
            }
            PermissionInfoCompat.getProtection(permissionInfo) == PermissionInfo.PROTECTION_DANGEROUS
        }
    }
}
