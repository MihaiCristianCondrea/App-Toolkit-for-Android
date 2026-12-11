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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.effects

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openPlayStoreForApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.InstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.validators.isValidPackageName
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.extensions.openInstalledApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.models.AppLaunchResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Launches the installed app identified by [packageName], or runs [onFallback] when launching does
 * not succeed. Returns `false` without querying [installedApps] or invoking [onFallback] when
 * [packageName] is invalid.
 */
internal suspend fun Context.openAppWithFallback(
    installedApps: InstalledAppsRepository,
    packageName: String,
    mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    onFallback: Context.(String) -> Boolean,
): Boolean {
    if (!packageName.isValidPackageName()) return false

    val result = openInstalledApp(
        installedApps = installedApps,
        packageName = packageName,
        mainDispatcher = mainDispatcher,
    )
    return result is AppLaunchResult.Launched || onFallback(packageName)
}

/**
 * Remembers a UI action that opens an installed app and runs [onFallback] when it cannot be
 * launched. Defaults to opening the app's Google Play listing for carousel cards.
 */
@Composable
internal fun rememberOpenAppAction(
    installedApps: InstalledAppsRepository,
    onFallback: Context.(String) -> Boolean = { packageName -> openPlayStoreForApp(packageName) },
): (AppSummary) -> Unit {
    val context = LocalContext.current
    val currentContext by rememberUpdatedState(newValue = context)
    val currentFallback by rememberUpdatedState(newValue = onFallback)
    val coroutineScope = rememberCoroutineScope()
    return remember(installedApps, coroutineScope) {
        { appInfo ->
            if (appInfo.packageName.isValidPackageName()) {
                coroutineScope.launch {
                    currentContext.openAppWithFallback(
                        installedApps = installedApps,
                        packageName = appInfo.packageName,
                        onFallback = currentFallback,
                    )
                }
            }
        }
    }
}
