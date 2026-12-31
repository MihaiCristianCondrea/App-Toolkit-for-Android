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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.effects

import android.content.Intent
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.AnalyticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.rememberTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.ShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics.appEntryEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics.appEntryPoint
import kotlinx.coroutines.channels.ReceiveChannel

/**
 * Opens the destinations the activity's intents ask for: the launch intent once, not again when
 * the activity is recreated, and every intent in [newIntents], including those that arrived before
 * the navigator existed.
 */
@Composable
internal fun DeepLinks(graph: ShellGraph, navigator: ShellNavigator, newIntents: ReceiveChannel<Intent>) {
    val activity = LocalActivity.current
    val telemetry: AnalyticsReporter = rememberTelemetry()
    var launchHandled by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(navigator) {
        if (!launchHandled) {
            launchHandled = true
            activity?.intent?.let { intent -> openIntent(intent, graph, navigator, telemetry) }
        }
    }
    LaunchedEffect(graph, navigator, newIntents) {
        for (intent in newIntents) {
            openIntent(intent, graph, navigator, telemetry)
        }
    }
}

/**
 * Reports where [intent] opened the app from, when that is certain, and opens the destination it
 * asks for. It runs once per intent: the launch intent is not seen again after a configuration
 * change or process death, so neither counts as an entry.
 */
private fun openIntent(intent: Intent, graph: ShellGraph, navigator: ShellNavigator, telemetry: AnalyticsReporter) {
    appEntryPoint(intent = intent, graph = graph)?.let { entryPoint ->
        telemetry.logEvent(event = appEntryEvent(entryPoint = entryPoint))
    }
    graph.keyFor(intent)?.let(navigator::navigate)
}
