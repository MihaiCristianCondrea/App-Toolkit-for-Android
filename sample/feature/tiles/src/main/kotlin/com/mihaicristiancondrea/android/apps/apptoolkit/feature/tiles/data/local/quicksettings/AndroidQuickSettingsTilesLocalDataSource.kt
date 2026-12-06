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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.local.quicksettings

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.provider.Settings
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.RequiresApi
import androidx.core.content.edit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.QuickSettingsConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.constants.TileServiceRequests
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services.models.TileServiceRequest
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.DispatcherProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.coroutines.dispatchers.StandardDispatchers
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Consumer
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

class AndroidQuickSettingsTilesLocalDataSource(
    private val context: Context,
    private val tileRequests: Map<String, TileServiceRequest> = TileServiceRequests.ALL,
    dispatchers: DispatcherProvider = StandardDispatchers(),
    private val sdkIntProvider: () -> Int = { Build.VERSION.SDK_INT },
) : QuickSettingsTilesLocalDataSource {

    @get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.TIRAMISU)
    override val supportsAddTileRequest: Boolean
        get() = sdkIntProvider() >= Build.VERSION_CODES.TIRAMISU

    /**
     * Runs one storage task at a time on the IO dispatcher, so membership writes apply in order and
     * [activeTileComponents] sees every write enqueued before it.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val storageDispatcher = dispatchers.io.limitedParallelism(1)
    private val storageScope = CoroutineScope(SupervisorJob() + storageDispatcher)

    private val addedTiles by lazy {
        context.getSharedPreferences(QuickSettingsConstants.PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Records whether [componentName] is in Quick Settings on a serialized IO dispatcher.
     *
     * Runs on a data-source-owned scope so service teardown in `TileService.onDestroy` cannot
     * cancel or reorder a trailing `onTileRemoved` update. A tile also reports membership every
     * time System UI starts listening, so unchanged values are skipped.
     */
    override fun recordTileAdded(componentName: String, added: Boolean) {
        storageScope.launch {
            persistTileAdded(componentName = componentName, added = added)
        }
    }

    private fun persistTileAdded(componentName: String, added: Boolean) {
        if (addedTiles.contains(componentName) && addedTiles.getBoolean(componentName, !added) == added) {
            return
        }
        addedTiles.edit(commit = true) { putBoolean(componentName, added) }
    }

    override suspend fun activeTileComponents(): Set<String> = withContext(storageDispatcher) {
        mergeActiveTileComponents(
            systemTiles = readSystemTiles(),
            recorded = addedTiles.all,
        )
    }

    override fun componentName(requestKey: String): String? =
        tileRequests[requestKey]?.componentName(context)?.flattenToString()

    override suspend fun requestAddTile(requestKey: String): TileRequestResult {
        if (supportsAddTileRequest) {
            val request = tileRequests[requestKey] ?: return TileRequestResult.Unavailable
            return requestAddTileOnTiramisu(request = request)
        }
        return TileRequestResult.Unsupported
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private suspend fun requestAddTileOnTiramisu(
        request: TileServiceRequest,
    ): TileRequestResult {
        val statusBarManager = context.getSystemService(StatusBarManager::class.java)
            ?: return TileRequestResult.Failed
        val componentName = request.componentName(context)
        val flattenedComponent = componentName.flattenToString()

        return suspendCancellableCoroutine { continuation ->
            val completed = AtomicBoolean(false)
            val callback = Consumer<Int> { resultCode ->
                if (!completed.compareAndSet(false, true)) return@Consumer
                if (!continuation.isActive) return@Consumer
                continuation.resume(
                    mapStatusBarResult(
                        resultCode = resultCode,
                        componentName = flattenedComponent,
                    ),
                )
            }
            try {
                statusBarManager.requestAddTileService(
                    componentName,
                    context.getString(request.labelResId),
                    Icon.createWithResource(context, request.iconResId),
                    context.mainExecutor,
                    callback,
                )
            } catch (_: SecurityException) {
                if (completed.compareAndSet(false, true) && continuation.isActive) {
                    continuation.resume(TileRequestResult.Failed)
                }
            } catch (_: IllegalArgumentException) {
                if (completed.compareAndSet(false, true) && continuation.isActive) {
                    continuation.resume(TileRequestResult.Failed)
                }
            }
        }
    }

    private fun readSystemTiles(): Set<String>? = try {
        Settings.Secure.getString(
            context.contentResolver,
            QuickSettingsConstants.SYSUI_QS_TILES_SETTING,
        )?.let { specs ->
            specs.split(',').mapNotNull { spec ->
                val component = spec.trim()
                    .removePrefix(QuickSettingsConstants.CUSTOM_TILE_PREFIX)
                    .removeSuffix(QuickSettingsConstants.CUSTOM_TILE_SUFFIX)
                ComponentName.unflattenFromString(component)?.flattenToString()
            }.toSet()
        }
    } catch (_: SecurityException) {
        null
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal fun mapStatusBarResult(
    resultCode: Int,
    componentName: String,
): TileRequestResult = when (resultCode) {
    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ->
        TileRequestResult.Added(componentName = componentName)

    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ->
        TileRequestResult.AlreadyAdded(componentName = componentName)

    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED ->
        TileRequestResult.Declined

    else -> TileRequestResult.Failed
}

/**
 * Components currently in Quick Settings, as far as this app can tell.
 *
 * [systemTiles] is SystemUI's own list, but it is a snapshot the app cannot depend on: SystemUI
 * does not publish it the moment `requestAddTileService` reports success, and some devices refuse
 * to read it at all, in which case it arrives as `null`. Taking it alone is what left a tile the
 * user had just added still reported as not added.
 *
 * So [recorded], the app's own record, wins over the snapshot in both directions.
 * `TrackedTileService` writes it from `onTileAdded`, `onStartListening`, and `onTileRemoved`, and
 * the add request writes it too, which covers the window before the system list catches up.
 * Components the app has no record of follow the snapshot.
 *
 * @param recorded Raw `SharedPreferences` contents; entries whose value is not a boolean are
 *   ignored rather than trusted.
 */
internal fun mergeActiveTileComponents(
    systemTiles: Set<String>?,
    recorded: Map<String, Any?>,
): Set<String> {
    val booleans: Map<String, Boolean> = recorded
        .mapNotNull { (component, added) -> (added as? Boolean)?.let { component to it } }
        .toMap()
    val recordedAsAdded: Set<String> = booleans.filterValues { it }.keys
    if (systemTiles == null) return recordedAsAdded

    val recordedAsRemoved: Set<String> = booleans.filterValues { !it }.keys
    return systemTiles - recordedAsRemoved + recordedAsAdded
}
