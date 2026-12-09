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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.views

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.util.Consumer
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.analytics.appIconsAppEntryEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MoreAppsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.views.MoreAppsBottomSheet
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry

/**
 * Listens for App Icons widget header intents on the host activity and presents
 * [MoreAppsBottomSheet] once the workspace is ready.
 *
 * The launch intent is inspected once across configuration changes so rotating or dismissing
 * the sheet does not re-open it or log a duplicate `app_entry`. New intents delivered while
 * the activity is running open the sheet in place. Unrecognized links are ignored.
 *
 * @param workspaceReady Whether startup has completed and a workspace is active underneath.
 */
@Composable
internal fun AppIconsMoreAppsSheet(
    workspaceReady: Boolean,
) {
    val activity = LocalActivity.current as? ComponentActivity
    val telemetry = LocalTelemetry.current
    var launchHandled by rememberSaveable { mutableStateOf(value = false) }
    var showSheet by rememberSaveable { mutableStateOf(value = false) }

    val handleIntent: (Intent) -> Unit = { intent ->
        if (MoreAppsLink.matches(intent = intent)) {
            telemetry.logEvent(event = appIconsAppEntryEvent())
            showSheet = true
        }
    }
    val currentHandleIntent by rememberUpdatedState(newValue = handleIntent)

    LaunchedEffect(activity) {
        if (!launchHandled) {
            launchHandled = true
            activity?.intent?.let(currentHandleIntent)
        }
    }

    if (activity != null) {
        DisposableEffect(activity) {
            val listener = Consumer<Intent> { intent -> currentHandleIntent(intent) }
            activity.addOnNewIntentListener(listener)
            onDispose { activity.removeOnNewIntentListener(listener) }
        }
    }

    if (workspaceReady && showSheet) {
        MoreAppsBottomSheet(
            onDismissRequest = { showSheet = false },
        )
    }
}
