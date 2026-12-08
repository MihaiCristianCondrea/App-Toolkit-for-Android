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
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.util.Consumer
import com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.analytics.paintChipsAppEntryEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemColor
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemPalette
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.models.SystemShade
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MaterialColorsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.MaterialColorsToolDialog
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry

/**
 * Listens for Paint Chips widget intents on the host activity and presents
 * [MaterialColorsToolDialog] as an expanded bottom sheet once the workspace is ready.
 *
 * The activity's launch intent is inspected once (saved across recreation so dismissing the sheet
 * or rotating does not re-open it or repeat `app_entry`). Subsequent intents delivered while the
 * activity is running update the selected colour in place without stacking a second sheet.
 * Malformed links are ignored.
 *
 * @param workspaceReady Whether startup has completed and a workspace (rather than a first-launch
 * start screen) is active underneath.
 * @param onAddWidget Asks the launcher to pin the Paint Chips widget, or null when unavailable.
 */
@Composable
internal fun PaintChipsMaterialColorsSheet(
    workspaceReady: Boolean,
    onAddWidget: (() -> Boolean)? = null,
) {
    val activity = LocalActivity.current as? ComponentActivity
    val telemetry = LocalTelemetry.current
    var launchHandled by rememberSaveable { mutableStateOf(value = false) }
    var selectedColor by rememberSaveable(stateSaver = SystemColorSaver) {
        mutableStateOf<SystemColor?>(value = null)
    }

    val handleIntent: (Intent) -> Unit = { intent ->
        val color = MaterialColorsLink.colorOf(intent = intent)
        if (color != null) {
            telemetry.logEvent(event = paintChipsAppEntryEvent())
            selectedColor = color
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

    val activeColor = selectedColor
    if (workspaceReady && activeColor != null) {
        MaterialColorsToolDialog(
            onClose = { selectedColor = null },
            selected = activeColor,
            onAddWidget = onAddWidget,
        )
    }
}

private val SystemColorSaver: Saver<SystemColor?, Any> = listSaver(
    save = { color ->
        if (color == null) emptyList() else listOf(color.palette.label, color.shade.value)
    },
    restore = { saved ->
        if (saved.size != 2) {
            null
        } else {
            val palette = (saved[0] as? String)?.let(SystemPalette::of)
            val shade = (saved[1] as? Int)?.let(SystemShade::of)
            if (palette != null && shade != null) {
                SystemColor(palette = palette, shade = shade)
            } else {
                null
            }
        }
    },
)
