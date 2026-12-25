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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.services

import android.content.ComponentName
import android.os.Build
import androidx.annotation.CallSuper
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.TrackedTileConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.ToolkitTilesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.TileText
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.services.SafeTileService
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.DiagnosticsReporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Base for the feature's Quick Settings tiles.
 *
 * Records system-confirmed membership through [ToolkitTilesRepository] when secure Quick Settings
 * configuration is unreadable, and lets a tile follow shared state only while System UI is
 * listening, so changes made elsewhere (the in-app tool, another tile, the system flashlight) show
 * up while the panel is open.
 */
abstract class TrackedTileService : SafeTileService(), KoinComponent {
    private val tilesRepository: ToolkitTilesRepository by inject()
    private val diagnostics: DiagnosticsReporter by inject()
    private val serviceScope = MainScope()
    private var listeningJob: Job? = null

    override fun onTileAdded() {
        super.onTileAdded()
        recordMembership(added = true)
    }

    override fun onTileRemoved() {
        super.onTileRemoved()
        recordMembership(added = false)
    }

    override fun onStartListening() {
        super.onStartListening()
        recordMembership(added = true)
    }

    @CallSuper
    override fun onStopListening() {
        listeningJob?.cancel()
        listeningJob = null
        super.onStopListening()
    }

    @CallSuper
    override fun onDestroy() {
        listeningJob?.cancel()
        listeningJob = null
        serviceScope.cancel()
        super.onDestroy()
    }

    /**
     * Renders every value of [flow] until System UI stops listening. Call from [onStartListening];
     * a second call replaces the first.
     *
     * Recoverable collection failures are reported to [DiagnosticsReporter] without crashing the
     * service, while [CancellationException] is rethrown.
     */
    protected fun <T> renderWhileListening(
        flow: Flow<T>,
        action: String = TrackedTileConstants.DEFAULT_RENDER_ACTION,
        render: (T) -> Unit,
    ) {
        listeningJob?.cancel()
        listeningJob = flow
            .onEach(render)
            .catch { error ->
                if (error is CancellationException) throw error
                if (error !is Exception) throw error
                diagnostics.recordNonFatal(
                    error,
                    attributes = mapOf(
                        TrackedTileConstants.ATTR_ACTION to action,
                        TrackedTileConstants.ATTR_SERVICE to this@TrackedTileService.javaClass.simpleName,
                    ),
                )
            }
            .launchIn(serviceScope)
    }

    /** Publishes [text] and [state] with the text placed where this Android version can show it. */
    protected fun publishTile(state: Int, text: TileText) {
        val visibleText = text.forSubtitleSupport(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
        updateTile {
            this.state = state
            label = visibleText.label
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                subtitle = visibleText.subtitle
            }
        }
    }

    /** Reports an action failure without letting it escape the service's coroutine scope. */
    protected fun launchTileAction(action: String, block: suspend () -> Unit) {
        serviceScope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                diagnostics.recordNonFatal(
                    error,
                    attributes = mapOf(
                        TrackedTileConstants.ATTR_ACTION to action,
                        TrackedTileConstants.ATTR_SERVICE to this@TrackedTileService.javaClass.simpleName,
                    ),
                )
            }
        }
    }

    private fun recordMembership(added: Boolean) {
        tilesRepository.recordTileMembership(ComponentName(this, javaClass).flattenToString(), added)
    }
}
