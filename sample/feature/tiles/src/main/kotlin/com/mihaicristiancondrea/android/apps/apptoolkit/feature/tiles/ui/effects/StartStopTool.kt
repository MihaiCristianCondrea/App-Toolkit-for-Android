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

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.LifecycleStartEffect

/**
 * Runs [start] while the app is started and [stop] when it stops or the tool leaves composition,
 * so a tool sheet left open does not keep a session or sensor running in the background.
 */
@Composable
internal fun StartStopTool(start: () -> Unit, stop: () -> Unit) {
    LifecycleStartEffect(Unit) {
        start()
        onStopOrDispose { stop() }
    }
}
