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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellSearch

/** Workspace that opened the current tool from a universal search result. */
internal val LocalToolSearchWorkspace = compositionLocalOf<String?> { null }

/**
 * The analytics of one tool sheet's visit: reports `tool_opened` once when the sheet opens, with
 * `search` as its source when the tab search was showing results and `card` otherwise, and keeps
 * the tool registered in [OpenToolSheets] while the sheet is shown, so uses inside it count as
 * the sheet's.
 *
 * Rotating or the app being recreated keeps the opening, so neither reports it again; closing the
 * sheet and opening it again does.
 *
 * @param toolId The tool whose sheet is shown.
 * @param source Where it was opened from, one of [ToolGa4Contract.ToolOpenSource]; null works it
 * out from the tab search as above.
 */
@Composable
internal fun ToolSheetVisit(toolId: String, source: String? = null) {
    val telemetry = LocalTelemetry.current
    val searchWorkspace = LocalToolSearchWorkspace.current
    val searching = searchWorkspace != null || !LocalShellSearch.current?.query.isNullOrBlank()
    var reported: Boolean by rememberSaveable(toolId) { mutableStateOf(value = false) }
    LaunchedEffect(toolId) {
        if (!reported) {
            reported = true
            val openedFrom: String = source
                ?: if (searching) ToolGa4Contract.ToolOpenSource.SEARCH else ToolGa4Contract.ToolOpenSource.CARD
            val workspace: String = if (openedFrom == ToolGa4Contract.ToolOpenSource.WIDGET) {
                toolWorkspace(toolId = toolId)
            } else {
                searchWorkspace ?: toolWorkspace(toolId = toolId)
            }
            telemetry.logEvent(
                toolOpenedEvent(
                    toolId = toolId,
                    source = openedFrom,
                    workspace = workspace,
                ),
            )
        }
    }
    DisposableEffect(toolId) {
        OpenToolSheets.opened(toolId)
        onDispose { OpenToolSheets.closed(toolId) }
    }
}
