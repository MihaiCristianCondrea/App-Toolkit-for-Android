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
package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.local

import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import androidx.core.content.pm.PermissionInfoCompat
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.getPackageInfoCompat
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.data.models.PermissionStatus
import kotlinx.coroutines.withContext

/**
 * [PermissionStatusDataSource] that reads the installed manifest and the device's permission
 * definitions from [PackageManager] on [DispatcherProvider.io].
 *
 * Keeps the application context, not the one it is given.
 */
class PackageManagerPermissionStatusDataSource(
    context: Context,
    private val dispatchers: DispatcherProvider,
) : PermissionStatusDataSource {
    private val context: Context = context.applicationContext

    override suspend fun statusesOf(permissions: List<String>): List<PermissionStatus> {
        if (permissions.isEmpty()) return emptyList()

        return withContext(context = dispatchers.io) {
            val packageManager = context.packageManager
            val declared = declaredPermissions(packageManager)
            permissions.map { permission ->
                PermissionStatus(
                    name = permission,
                    isDeclared = permission in declared,
                    isGranted = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED,
                    isRuntime = isRuntimePermission(packageManager, permission),
                )
            }
        }
    }

    private fun declaredPermissions(packageManager: PackageManager): Set<String> = try {
        packageManager.getPackageInfoCompat(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions
            ?.toSet()
            .orEmpty()
    } catch (_: PackageManager.NameNotFoundException) {
        emptySet()
    }

    private fun isRuntimePermission(packageManager: PackageManager, permission: String): Boolean = try {
        val permissionInfo = packageManager.getPermissionInfo(permission, 0)
        PermissionInfoCompat.getProtection(permissionInfo) == PermissionInfo.PROTECTION_DANGEROUS
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }
}
