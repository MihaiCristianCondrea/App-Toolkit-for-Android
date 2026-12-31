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
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.util.Consumer
import kotlinx.coroutines.channels.Channel

/**
 * The intents the activity receives while it runs, buffered until [DeepLinks] can open them. Empty
 * where there is no activity to deliver them.
 */
@Composable
internal fun rememberNewIntents(): Channel<Intent> {
    val activity = LocalActivity.current as? ComponentActivity
    val intents = remember { Channel<Intent>(Channel.UNLIMITED) }
    if (activity != null) {
        DisposableEffect(activity, intents) {
            val listener = Consumer<Intent> { intent -> intents.trySend(intent) }
            activity.addOnNewIntentListener(listener)
            onDispose { activity.removeOnNewIntentListener(listener) }
        }
    }
    return intents
}
