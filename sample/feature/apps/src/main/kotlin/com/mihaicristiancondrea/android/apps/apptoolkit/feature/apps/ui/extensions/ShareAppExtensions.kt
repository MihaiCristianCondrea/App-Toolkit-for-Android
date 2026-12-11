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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.extensions

import android.content.Context
import android.content.Intent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.constants.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.startActivitySafely
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.validators.isValidPackageName

/**
 * Shares the Play Store listing for [packageName] using the Apps feature's localized subject,
 * message, and chooser title.
 *
 * Returns `false` without launching an activity when [packageName] is not a valid Android package
 * name or no activity handles the share chooser.
 */
internal fun Context.shareAppListing(
    packageName: String,
    appName: String,
): Boolean {
    if (!packageName.isValidPackageName()) return false

    val playStoreUrl = "${AppLinks.PLAY_STORE_APP}$packageName"
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, appName)
        putExtra(
            Intent.EXTRA_TEXT,
            getString(R.string.app_details_share_text, appName, playStoreUrl),
        )
    }

    val chooser = Intent.createChooser(
        sendIntent,
        getString(R.string.app_details_share_title),
    )

    return startActivitySafely(intent = chooser)
}
