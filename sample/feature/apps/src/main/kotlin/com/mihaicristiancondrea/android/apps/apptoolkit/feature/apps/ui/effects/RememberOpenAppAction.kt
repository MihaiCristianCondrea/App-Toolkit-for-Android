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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.data.models.AppSummary
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.AppLaunchResult
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.InstalledAppsRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.openInstalledApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.openPlayStoreForApp
import kotlinx.coroutines.launch

/** Opens the installed app and falls back to its Play Store listing. */
@Composable
internal fun rememberOpenAppAction(
    installedApps: InstalledAppsRepository,
): (AppSummary) -> Unit {
    val context = LocalContext.current
    val currentContext by rememberUpdatedState(newValue = context)
    val coroutineScope = rememberCoroutineScope()
    return remember(installedApps, coroutineScope) {
        { appInfo ->
            if (appInfo.packageName.isNotEmpty()) {
                coroutineScope.launch {
                    val activeContext = currentContext
                    val result = activeContext.openInstalledApp(
                        installedApps = installedApps,
                        packageName = appInfo.packageName,
                    )
                    if (result !is AppLaunchResult.Launched) {
                        activeContext.openPlayStoreForApp(appInfo.packageName)
                    }
                }
            }
        }
    }
}
