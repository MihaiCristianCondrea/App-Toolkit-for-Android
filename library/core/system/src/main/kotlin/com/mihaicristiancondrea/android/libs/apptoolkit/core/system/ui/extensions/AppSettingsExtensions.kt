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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.extensions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.startActivitySafely
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.validators.isValidPackageName
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.constants.AppActionConstants

/**
 * Opens Android's App info screen for [packageName], falling back through broader application
 * settings screens and general system settings when OEM builds omit a target activity.
 *
 * Returns `false` without launching an activity when [packageName] is not a valid Android package
 * name or no settings handler is available.
 */
fun Context.openAppInfoSettings(packageName: String = this.packageName): Boolean {
    if (!packageName.isValidPackageName()) return false

    return startFirstAvailable(
        appInfoSettingsIntent(packageName),
        Intent(Settings.ACTION_APPLICATION_SETTINGS),
        Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
    )
}

/**
 * Opens Android's per-app notification settings for [packageName], including legacy OEM extras,
 * and falls back to [openAppInfoSettings] when the notification settings activity is unavailable.
 *
 * Returns `false` without launching an activity when [packageName] is not a valid Android package
 * name or no settings handler is available.
 *
 * The extra intent values are for older and OEM Settings apps, and are harmless when ignored.
 */
fun Context.openAppNotificationSettings(packageName: String): Boolean {
    if (!packageName.isValidPackageName()) return false

    val notificationIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        putExtra(AppActionConstants.LEGACY_EXTRA_APP_PACKAGE, packageName)
        putExtra(AppActionConstants.LEGACY_PROVIDER_EXTRA_APP_PACKAGE, packageName)
    }

    return startActivitySafely(intent = notificationIntent) || openAppInfoSettings(packageName)
}

private fun appInfoSettingsIntent(packageName: String): Intent =
    Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts(AppActionConstants.PACKAGE_URI_SCHEME, packageName, null),
    )

private fun Context.startFirstAvailable(vararg intents: Intent): Boolean =
    intents.any { intent -> startActivitySafely(intent = intent) }
