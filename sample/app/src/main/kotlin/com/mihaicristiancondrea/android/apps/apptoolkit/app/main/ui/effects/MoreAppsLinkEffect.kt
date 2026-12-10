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

package com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.effects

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
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MoreAppsLink

/**
 * Calls [onMoreAppsLink] for each App Icons widget [MoreAppsLink] the activity receives: the one it
 * was launched with, once across configuration changes, and any that arrive while it runs.
 *
 * The shell's deep link opens Quick Tools for the same intent; this only asks Quick Tools to scroll
 * to its More apps section.
 */
@Composable
internal fun MoreAppsLinkEffect(onMoreAppsLink: () -> Unit) {
    val activity = LocalActivity.current as? ComponentActivity
    var launchHandled by rememberSaveable { mutableStateOf(value = false) }
    val currentOnMoreAppsLink by rememberUpdatedState(newValue = onMoreAppsLink)
    val handleIntent: (Intent) -> Unit = { intent ->
        if (MoreAppsLink.matches(intent = intent)) currentOnMoreAppsLink()
    }

    LaunchedEffect(activity) {
        if (!launchHandled && activity != null) {
            launchHandled = true
            activity.intent?.let(handleIntent)
        }
    }

    if (activity != null) {
        DisposableEffect(activity) {
            val listener = Consumer<Intent> { intent -> handleIntent(intent) }
            activity.addOnNewIntentListener(listener)
            onDispose { activity.removeOnNewIntentListener(listener) }
        }
    }
}
