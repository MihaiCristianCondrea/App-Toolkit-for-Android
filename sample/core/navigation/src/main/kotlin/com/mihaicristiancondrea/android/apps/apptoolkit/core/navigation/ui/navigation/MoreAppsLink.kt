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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation

import android.content.Intent
import android.net.Uri

/**
 * The external link the App Icons widget header sends to open the More Apps bottom sheet inside
 * App Toolkit.
 *
 * [intentFor] attaches a fixed data URI (`apptoolkit://more-apps`) and scopes delivery to the host
 * package. [matches] validates the action, scheme, host and empty path before the host activity
 * opens the sheet.
 */
object MoreAppsLink {

    /** The intent action the App Icons widget header sends; the main activity declares a filter for it. */
    const val ACTION_OPEN_MORE_APPS: String =
        "com.mihaicristiancondrea.android.apps.apptoolkit.action.OPEN_MORE_APPS"

    /** The scheme of the link's data URI, `apptoolkit://more-apps`. */
    const val SCHEME: String = "apptoolkit"

    /** The host of the link's data URI. */
    const val HOST: String = "more-apps"

    /** Returns the intent that opens the More Apps bottom sheet in [packageName]. */
    fun intentFor(packageName: String): Intent =
        Intent(ACTION_OPEN_MORE_APPS, uri()).setPackage(packageName)

    /** Returns true when [intent] is a valid More Apps bottom sheet link. */
    fun matches(intent: Intent): Boolean {
        if (intent.action != ACTION_OPEN_MORE_APPS) return false
        val uri: Uri = intent.data ?: return false
        return uri.scheme == SCHEME && uri.host == HOST && uri.pathSegments.isEmpty()
    }

    private fun uri(): Uri = Uri.Builder()
        .scheme(SCHEME)
        .authority(HOST)
        .build()
}
