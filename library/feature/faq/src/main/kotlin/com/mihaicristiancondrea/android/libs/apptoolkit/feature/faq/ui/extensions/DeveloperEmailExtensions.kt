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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.extensions

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.core.net.toUri
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.constants.links.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.startActivitySafely
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.R

/**
 * Composes an email to the developer using ACTION_SENDTO (mailto:).
 */
fun Context.sendEmailToDeveloper(
    @StringRes applicationNameRes: Int,
): Boolean {
    val developerEmail = AppLinks.CONTACT_EMAIL
    val appName = getString(applicationNameRes)

    val subject = getString(R.string.feedback_for, appName)
    val body = getString(R.string.dear_developer) + "\n\n"

    val mailtoUri: Uri = "mailto:$developerEmail".toUri().buildUpon()
        .appendQueryParameter("subject", subject)
        .appendQueryParameter("body", body)
        .build()

    val sendTo = Intent(Intent.ACTION_SENDTO, mailtoUri)
    val chooser = Intent.createChooser(sendTo, getString(CommonR.string.send_email_using))
    return startActivitySafely(chooser)
}
