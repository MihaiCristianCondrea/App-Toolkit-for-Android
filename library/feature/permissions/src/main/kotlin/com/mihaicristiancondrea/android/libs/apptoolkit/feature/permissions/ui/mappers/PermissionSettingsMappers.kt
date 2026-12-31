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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.mappers

import android.Manifest
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.models.SettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.models.Permission
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.models.PermissionTextResources

@Composable
internal fun List<Permission>.toPermissionSettingsConfig(): SettingsConfig {
    val context = LocalContext.current
    val permissionsByProtection = groupBy(Permission::protection)
    val categories = Permission.Protection.entries.mapNotNull { protection ->
        val permissions = permissionsByProtection[protection] ?: return@mapNotNull null
        SettingsCategory(
            title = when (protection) {
                Permission.Protection.Normal -> stringResource(id = R.string.normal)
                Permission.Protection.Runtime -> stringResource(id = R.string.runtime)
                Permission.Protection.Other -> stringResource(id = R.string.other_permissions)
            },
            preferences = permissions.sortedBy(Permission::name).map { permission ->
                val resources = permissionTextResources(name = permission.name)
                SettingsPreference(
                    key = permission.name,
                    title = resources?.let { stringResource(id = it.title) }
                        ?: permission.label ?: permission.name,
                    summary = resources?.let { stringResource(id = it.summary) }
                        ?: permission.description ?: permission.name.takeIf {
                            permission.label != null && permission.label != permission.name
                        },
                    action = permission.link?.let { link -> { context.openUrl(url = link) } },
                )
            },
        )
    }
    return SettingsConfig(categories = categories)
}

private fun permissionTextResources(name: String): PermissionTextResources? = when (name) {
    Manifest.permission.ACCESS_NETWORK_STATE -> PermissionTextResources(
        title = R.string.access_network_state,
        summary = R.string.summary_preference_permissions_access_network_state,
    )
    "com.google.android.gms.permission.AD_ID" -> PermissionTextResources(
        title = R.string.ad_id,
        summary = R.string.summary_preference_permissions_ad_id,
    )
    "com.android.vending.BILLING" -> PermissionTextResources(
        title = R.string.billing,
        summary = R.string.summary_preference_permissions_billing,
    )
    "com.android.vending.CHECK_LICENSE" -> PermissionTextResources(
        title = R.string.check_license,
        summary = R.string.summary_preference_permissions_check_license,
    )
    Manifest.permission.FOREGROUND_SERVICE -> PermissionTextResources(
        title = R.string.foreground_service,
        summary = R.string.summary_preference_permissions_foreground_service,
    )
    Manifest.permission.INTERNET -> PermissionTextResources(
        title = R.string.internet,
        summary = R.string.summary_preference_permissions_internet,
    )
    Manifest.permission.POST_NOTIFICATIONS -> PermissionTextResources(
        title = R.string.post_notifications,
        summary = R.string.summary_preference_permissions_post_notifications,
    )
    Manifest.permission.WAKE_LOCK -> PermissionTextResources(
        title = R.string.wake_lock,
        summary = R.string.summary_preference_permissions_wake_lock,
    )
    else -> null
}
