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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.local

import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import androidx.core.content.pm.PermissionInfoCompat
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.extensions.getPackageInfoCompat
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.constants.PermissionFlagConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.models.Permission
import kotlinx.coroutines.withContext

internal class PermissionCatalogLocalDataSource(
    context: Context,
    private val dispatchers: DispatcherProvider,
) {
    private val context = context.applicationContext

    suspend fun readPermissions(): List<Permission> = withContext(context = dispatchers.io) {
        val manager = context.packageManager
        val host = manager.getPackageInfoCompat(
            packageName = context.packageName,
            flags = PackageManager.GET_PERMISSIONS,
        )
        val flags = host.requestedPermissionsFlags
        val names = host.requestedPermissions.orEmpty().filterIndexed { index, _ ->
            val permissionFlags = flags?.getOrNull(index) ?: 0
            permissionFlags and PermissionFlagConstants.REQUESTED_IMPLICITLY == 0
        }

        names.distinct().map { name ->
            val info = try {
                manager.getPermissionInfo(name, 0)
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
            val protection = when (info?.let(PermissionInfoCompat::getProtection)) {
                PermissionInfo.PROTECTION_NORMAL -> Permission.Protection.Normal
                PermissionInfo.PROTECTION_DANGEROUS -> Permission.Protection.Runtime
                else -> Permission.Protection.Other
            }
            Permission(
                name = name,
                protection = protection,
                label = info?.loadLabel(manager)?.toString()?.takeIf(String::isNotBlank),
                description = info?.loadDescription(manager)?.toString()?.takeIf(String::isNotBlank),
            )
        }
    }
}
