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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.receivers.PaintChipsWidgetReceiver

/**
 * Whether this device can show the Paint Chips widget and its launcher can add one at the app's
 * request: Android 12 or later, with a launcher that supports pinning widgets.
 */
fun canRequestPaintChipsWidget(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported

/**
 * Asks the launcher to add a Paint Chips widget; the launcher then asks the person where to put it.
 *
 * @return Whether the launcher accepted the request. False on versions or launchers that cannot
 * add the widget, where nothing is shown.
 */
fun requestPaintChipsWidget(context: Context): Boolean =
    canRequestPaintChipsWidget(context = context) &&
        AppWidgetManager.getInstance(context).requestPinAppWidget(
            ComponentName(context, PaintChipsWidgetReceiver::class.java),
            null,
            null,
        )

/**
 * The Material Colors tool's "Add Paint Chips widget" action: a request to the launcher that returns
 * whether it was accepted, or null where [canRequestPaintChipsWidget] is false, so the tool hides
 * the action on Android 11 and earlier and on launchers that cannot pin widgets.
 */
@Composable
fun rememberPaintChipsWidgetRequest(): (() -> Boolean)? {
    val context: Context = LocalContext.current.applicationContext
    return remember(context) {
        if (canRequestPaintChipsWidget(context = context)) {
            { requestPaintChipsWidget(context = context) }
        } else {
            null
        }
    }
}
