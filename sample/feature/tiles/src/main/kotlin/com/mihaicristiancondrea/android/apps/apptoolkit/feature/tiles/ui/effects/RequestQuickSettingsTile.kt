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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.TileRequestResult
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories.ToolkitTilesRepository
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.TileRequestFeedback
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.extensions.isAvailableAt
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.findActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * Coordinates pending Quick Settings add-tile requests for a screen.
 *
 * Validates that the host activity is alive and resumed before requesting the system prompt,
 * ignores duplicate or obsolete callbacks, delegates the platform call and membership recording to
 * [ToolkitTilesRepository], and shows localized Toast feedback from [TileRequestResult.toFeedback].
 */
@Composable
internal fun RequestQuickSettingsTileEffect(
    pendingRequestKey: String?,
    onRequestLaunched: () -> Unit,
    onRequestFinished: (requestKey: String, result: TileRequestResult) -> Unit,
    repository: ToolkitTilesRepository = koinInject(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnLaunched by rememberUpdatedState(onRequestLaunched)
    val currentOnFinished by rememberUpdatedState(onRequestFinished)
    val coordinator = remember(repository) {
        QuickSettingsTileRequestCoordinator(repository = repository)
    }

    DisposableEffect(coordinator) {
        onDispose { coordinator.cancel() }
    }

    LaunchedEffect(pendingRequestKey, coordinator) {
        val requestKey = pendingRequestKey ?: return@LaunchedEffect
        currentOnLaunched()
        coordinator.request(
            scope = scope,
            requestKey = requestKey,
            canLaunchPrompt = {
                context.findActivity()?.isAvailableAt(Lifecycle.State.RESUMED) == true
            },
            canShowFeedback = {
                context.findActivity()?.isAvailable == true
            },
            showFeedback = { feedback ->
                Toast.makeText(context, feedback.messageResId, feedback.duration).show()
            },
            onFinished = { key, result ->
                currentOnFinished(key, result)
            },
        )
    }
}

/**
 * Guards an in-flight Quick Settings add-tile request against duplicate triggers, superseded
 * requests, and late callbacks after disposal.
 */
internal class QuickSettingsTileRequestCoordinator(
    private val repository: ToolkitTilesRepository,
) {
    private var activeToken: Long = 0L
    private var activeRequestKey: String? = null
    private var activeJob: Job? = null

    fun request(
        scope: CoroutineScope,
        requestKey: String,
        canLaunchPrompt: () -> Boolean,
        canShowFeedback: () -> Boolean,
        showFeedback: (TileRequestFeedback) -> Unit,
        onFinished: (requestKey: String, result: TileRequestResult) -> Unit,
    ) {
        if (!canLaunchPrompt()) return
        if (activeJob?.isActive == true && activeRequestKey == requestKey) return

        val token = ++activeToken
        activeJob?.cancel()
        activeRequestKey = requestKey

        activeJob = scope.launch {
            try {
                val result = repository.requestAddTile(requestKey)
                if (token != activeToken) return@launch
                activeRequestKey = null
                if (canShowFeedback()) {
                    result.toFeedback()?.let(showFeedback)
                }
                onFinished(requestKey, result)
            } finally {
                if (token == activeToken) {
                    activeRequestKey = null
                }
            }
        }
    }

    fun cancel() {
        activeToken++
        activeRequestKey = null
        activeJob?.cancel()
        activeJob = null
    }
}
