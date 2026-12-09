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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.repositories

import android.graphics.Bitmap
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.repositories.DeveloperAppsRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.constants.AppIconsWidgetBitmapConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.local.AndroidWidgetAppsDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.local.WidgetBitmapBudgetDataSource
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.models.WidgetApp
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.data.remote.CoilWidgetIconDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.InstalledAppsRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit

/**
 * Loads the full developer catalog for the App Icons widget while keeping icon decoding within
 * the display's `RemoteViews` bitmap budget and bounding concurrent PackageManager and Coil work.
 *
 * Prefers installed launcher icons, then Coil's shared cache/network loader, and shares a single
 * decoded fallback icon instance across any entries that fail to load.
 */
internal class DefaultWidgetAppsRepository(
    private val developerApps: DeveloperAppsRepository,
    private val local: AndroidWidgetAppsDataSource,
    private val remote: CoilWidgetIconDataSource,
    private val installedApps: InstalledAppsRepository,
    private val bitmapBudget: WidgetBitmapBudgetDataSource,
) : WidgetAppsRepository {

    override suspend fun savedApps(): List<WidgetApp>? =
        developerApps.savedDeveloperApps()?.loadIcons()

    override suspend fun fetchApps(): List<WidgetApp> =
        developerApps.fetchDeveloperApps().loadIcons()

    private suspend fun List<AppSummary>.loadIcons(): List<WidgetApp> {
        if (isEmpty()) return emptyList()
        val iconSizePx = bitmapBudget.iconSizePxFor(appCount = size)
        val semaphore = Semaphore(permits = AppIconsWidgetBitmapConstants.MAX_CONCURRENT_ICON_LOADS)
        val fallbackMutex = Mutex()
        var sharedFallbackIcon: Bitmap? = null

        suspend fun resolveFallbackIcon(): Bitmap = fallbackMutex.withLock {
            sharedFallbackIcon ?: local.fallbackIcon(iconSizePx).also { sharedFallbackIcon = it }
        }

        return coroutineScope {
            map { app ->
                async {
                    semaphore.withPermit {
                        val icon = local.installedIcon(app.packageName, iconSizePx)
                            ?: remote.icon(app.iconUrl, iconSizePx)
                            ?: resolveFallbackIcon()
                        WidgetApp(
                            app = app,
                            icon = icon,
                            launchIntent = installedApps.getLaunchIntent(app.packageName),
                        )
                    }
                }
            }.awaitAll()
        }
    }
}
