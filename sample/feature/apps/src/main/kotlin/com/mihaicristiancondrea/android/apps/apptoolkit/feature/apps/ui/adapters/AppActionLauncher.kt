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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.adapters

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Stable
import androidx.core.net.toUri
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.constants.AppActionLauncherConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.extensions.asExternalActivityIntent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.extensions.toPackageUri
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.validators.isProbablyValidPackageName
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.AppLaunchResult
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.InstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.constants.links.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.openInstalledApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.openPlayStoreForApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.startActivitySafely

/**
 * Bridges a selected catalog app to public Android Settings pages, the Play Store, the share sheet
 * and the installed app's launcher.
 *
 * It opens public Settings pages instead of mutating settings, so the app detail sheet stays
 * reliable across Android releases and OEM skins. Every action returns `false` for an implausible
 * package name and never throws for an activity that cannot be started.
 */
@Stable
class AppActionLauncher(
    private val context: Context,
    private val installedApps: InstalledAppsRepository,
) {

    /** Launches the installed app, falling back to its App info page. */
    suspend fun openApp(packageName: String): Boolean {
        if (!packageName.isProbablyValidPackageName()) return false

        val result = context.openInstalledApp(installedApps = installedApps, packageName = packageName)
        return result is AppLaunchResult.Launched || openAppInfo(packageName)
    }

    fun openAppInfo(packageName: String): Boolean {
        if (!packageName.isProbablyValidPackageName()) return false

        return startFirstAvailable(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                packageName.toPackageUri(),
            ),
            Intent(Settings.ACTION_APPLICATION_SETTINGS),
            Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
    }

    fun openNotifications(packageName: String): Boolean {
        if (!packageName.isProbablyValidPackageName()) return false

        val notificationIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)

            // OEM/old Settings compatibility. Harmless if ignored.
            putExtra(AppActionLauncherConstants.LEGACY_EXTRA_APP_PACKAGE, packageName)
            putExtra(AppActionLauncherConstants.LEGACY_PROVIDER_EXTRA_APP_PACKAGE, packageName)
        }

        return startFirstAvailable(notificationIntent, appInfoIntent(packageName))
    }

    /**
     * Opens app info because the permission subpage has no stable public intent across OEMs.
     */
    fun openPermissions(packageName: String): Boolean = openAppInfo(packageName)

    /**
     * Opens app info because the per-app storage subpage has no stable public intent.
     * Storage-volume access targets a different screen.
     */
    fun openStorage(packageName: String): Boolean = openAppInfo(packageName)

    /**
     * Opens app info because the per-app battery subpage has no stable public intent.
     * Battery-saver and optimization actions target broader settings.
     */
    fun openBattery(packageName: String): Boolean = openAppInfo(packageName)

    /** Opens the Play Store app on the listing first, then the Toolkit's market and web fallbacks. */
    fun openPlayStore(packageName: String): Boolean {
        if (!packageName.isProbablyValidPackageName()) return false

        val playStoreListing = Intent(
            Intent.ACTION_VIEW,
            "${AppLinks.MARKET_APP_PAGE}$packageName".toUri(),
        ).apply {
            setPackage(AppActionLauncherConstants.PLAY_STORE_PACKAGE_NAME)
        }

        return startFirstAvailable(playStoreListing) || context.openPlayStoreForApp(packageName)
    }

    /** Shares the listing with this feature's own subject and text, which the Toolkit's share lacks. */
    fun shareApp(packageName: String, appName: String): Boolean {
        if (!packageName.isProbablyValidPackageName()) return false

        val playStoreUrl = "${AppLinks.PLAY_STORE_APP}$packageName"

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, appName)
            putExtra(
                Intent.EXTRA_TEXT,
                context.getString(R.string.app_details_share_text, appName, playStoreUrl),
            )
        }

        val chooser = Intent.createChooser(
            sendIntent,
            context.getString(R.string.app_details_share_title),
        )

        return startFirstAvailable(chooser)
    }

    private fun appInfoIntent(packageName: String): Intent {
        return Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            packageName.toPackageUri(),
        )
    }

    private fun startFirstAvailable(vararg intents: Intent): Boolean {
        return intents.any { intent ->
            context.startActivitySafely(intent = intent.asExternalActivityIntent())
        }
    }
}
