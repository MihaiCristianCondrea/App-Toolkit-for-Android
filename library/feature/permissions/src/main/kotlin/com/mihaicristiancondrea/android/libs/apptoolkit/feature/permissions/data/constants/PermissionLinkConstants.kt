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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.constants

/** The pages that explain a permission unless the app names its own. */
internal object PermissionLinkConstants {
    const val ANDROID_PREFIX: String = "android.permission."
    const val ANDROID_REFERENCE: String = "https://developer.android.com/reference/android/Manifest.permission#"

    /** Android documents the permissions of its advertising services on a page of their own. */
    const val AD_SERVICES_PREFIX: String = "android.permission.ACCESS_ADSERVICES_"
    const val AD_SERVICES_REFERENCE: String =
        "https://developer.android.com/reference/android/adservices/common/AdServicesPermissions#"

    /** The permissions that App Toolkit's libraries add to an app, by name. */
    val LIBRARY_LINKS: Map<String, String> = mapOf(
        "com.android.vending.BILLING" to "https://developer.android.com/google/play/billing",
        "com.android.vending.CHECK_LICENSE" to "https://developer.android.com/google/play/licensing",
        "com.google.android.c2dm.permission.RECEIVE" to "https://firebase.google.com/docs/cloud-messaging",
        "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE" to
            "https://developer.android.com/google/play/installreferrer",
        "com.google.android.gms.permission.AD_ID" to
            "https://support.google.com/googleplay/android-developer/answer/6048248",
    )
}
