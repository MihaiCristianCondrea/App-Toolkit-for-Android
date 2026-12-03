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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.core.net.toUri
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.AppLaunchResult
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.InstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.constants.links.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.intent.requireNewTask
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Attempts the launch and catches failures instead of using `resolveActivity`, which can reject
 * valid handlers under Android 11 package visibility rules.
 */
fun Context.startActivitySafely(
    intent: Intent,
    addNewTaskFlag: Boolean = true,
    onFailure: (Throwable) -> Unit = {},
): Boolean {
    val launchIntent = if (addNewTaskFlag) intent.requireNewTask(this) else intent

    return runCatching { startActivity(launchIntent) }
        .onFailure(onFailure)
        .fold(
            onSuccess = { true },
            onFailure = { false }
        )
}

/**
 * Launches the installed app identified by [packageName] without showing platform UI on failure.
 *
 * Uses the API 33+ launch token from [installedApps] when available, then falls back to the
 * standard launcher intent. Package lookups stay on [installedApps]'s IO dispatcher, while the
 * activity start runs on [mainDispatcher]. Callers decide how to react to
 * [AppLaunchResult.NotInstalled] or [AppLaunchResult.Failed] (for example, opening Google Play or
 * showing a message).
 */
suspend fun Context.openInstalledApp(
    installedApps: InstalledAppsRepository,
    packageName: String,
    mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
): AppLaunchResult {
    if (packageName.isBlank()) return AppLaunchResult.NotInstalled

    var senderFailure: Throwable? = null
    val launchSender = installedApps.getLaunchIntentSender(packageName)
    if (launchSender != null) {
        val launched = withContext(mainDispatcher) {
            try {
                startIntentSender(launchSender, null, 0, 0, 0)
                true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (throwable: Throwable) {
                senderFailure = throwable
                false
            }
        }
        if (launched) return AppLaunchResult.Launched
    }

    val launchIntent = installedApps.getLaunchIntent(packageName)
        ?: return senderFailure?.let(AppLaunchResult::Failed) ?: AppLaunchResult.NotInstalled

    return withContext(mainDispatcher) {
        var launchFailure: Throwable? = null
        val started = startActivitySafely(
            intent = launchIntent,
            onFailure = { launchFailure = it },
        )
        if (started) {
            AppLaunchResult.Launched
        } else {
            val cause = launchFailure ?: senderFailure ?: IllegalStateException("Failed to launch $packageName")
            if (cause is CancellationException) throw cause
            AppLaunchResult.Failed(cause)
        }
    }
}

/**
 * Opens [url] in the browser or the app registered for it.
 *
 * Returns `false`, without starting anything, when [url] is blank or no activity handles it.
 */
fun Context.openUrl(url: String): Boolean {
    val trimmed = url.trim()
    if (trimmed.isBlank()) return false

    val intent = Intent(Intent.ACTION_VIEW, trimmed.toUri()).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
    }
    return startActivitySafely(intent)
}

/**
 * Opens system display settings, with a fallback to general settings.
 */
fun Context.openDisplaySettings(): Boolean {
    val display = Intent(Settings.ACTION_DISPLAY_SETTINGS)
    val general = Intent(Settings.ACTION_SETTINGS)
    return startActivitySafely(display) || startActivitySafely(general)
}

/**
 * Opens the Play Store page for [packageName], falling back to HTTPS.
 */
fun Context.openPlayStoreForApp(packageName: String): Boolean {
    val market = Intent(Intent.ACTION_VIEW, "${AppLinks.MARKET_APP_PAGE}$packageName".toUri())
    if (startActivitySafely(market)) return true
    return openUrl("${AppLinks.PLAY_STORE_APP}$packageName")
}

/**
 * Opens the app's Storage & cache page when Settings supports the AOSP action, otherwise App info.
 * The direct action is not part of the public SDK, so try it without a version or resolver check.
 */
fun Context.openAppStorageSettings(): Boolean {
    val packageUri = Uri.fromParts("package", packageName, null)
    val storage = Intent("com.android.settings.APP_STORAGE_SETTINGS", packageUri)
    val appDetails = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri)
    return startActivitySafely(intent = storage) || startActivitySafely(intent = appDetails)
}

/**
 * Opens app notification settings, falling back to app details and then general settings when a
 * launch fails.
 */
fun Context.openAppNotificationSettings(): Boolean {
    val pkg = this.packageName

    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, pkg)
        putExtra(Settings.EXTRA_CHANNEL_ID, 0)
    }
    if (startActivitySafely(intent)) return true

    val appDetails = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", pkg, null)
    }
    if (startActivitySafely(appDetails)) return true

    return startActivitySafely(Intent(Settings.ACTION_SETTINGS))
}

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
    val chooser = Intent.createChooser(sendTo, getString(R.string.send_email_using))
    return startActivitySafely(chooser)
}

/**
 * Shares a Play Store link for [packageName] using ACTION_SEND.
 */
fun Context.shareApp(
    @StringRes shareMessageFormat: Int,
    packageName: String = this.packageName,
): Boolean {
    val message = getString(shareMessageFormat, "${AppLinks.PLAY_STORE_APP}$packageName")

    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }

    val chooser = Intent.createChooser(send, getString(R.string.send_email_using))
    return startActivitySafely(chooser)
}
