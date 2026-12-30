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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.models

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.constants.PermissionLinkConstants

/**
 * The web pages that explain the app's permissions. A tap on a permission opens its page.
 *
 * Android's own permissions lead to their entry in the Android reference, and the permissions that
 * App Toolkit's libraries add lead to the documentation of the service behind them. Any other
 * permission has no page until the app names one, and its row can't be tapped.
 *
 * @param links Pages by full permission name, such as `Manifest.permission.CAMERA`. They win over
 * the defaults, and `null` leaves a permission without a page.
 */
class PermissionLinks(private val links: Map<String, String?> = emptyMap()) {

    /** The page that explains [permission], or `null` when it has none. */
    fun linkFor(permission: String): String? = when {
        permission in links -> links[permission]
        permission in PermissionLinkConstants.LIBRARY_LINKS -> PermissionLinkConstants.LIBRARY_LINKS[permission]
        permission.startsWith(PermissionLinkConstants.AD_SERVICES_PREFIX) ->
            PermissionLinkConstants.AD_SERVICES_REFERENCE + permission.removePrefix(PermissionLinkConstants.ANDROID_PREFIX)
        permission.startsWith(PermissionLinkConstants.ANDROID_PREFIX) ->
            PermissionLinkConstants.ANDROID_REFERENCE + permission.removePrefix(PermissionLinkConstants.ANDROID_PREFIX)
        else -> null
    }
}
