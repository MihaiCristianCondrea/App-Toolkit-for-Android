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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.receivers

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Build
import android.os.Bundle
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.paintchips.ui.paintChipsRemoteViews

/**
 * The Paint Chips home screen widget: Android's five dynamic colour palettes as a grid of labelled
 * chips that shows more palettes and tones as it grows, after Android 12's Easter egg widget.
 *
 * Android 12 (API 31) and later only: the manifest enables it there, so it is in the widget picker
 * from installation, and leaves it disabled on older versions, which have no dynamic palettes.
 * Every size's layout is sent at once and the chips' colours are resources the launcher resolves,
 * so nothing runs on a schedule, on a resize or on a wallpaper change.
 */
class PaintChipsWidgetReceiver : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val views = paintChipsRemoteViews(context = context)
        appWidgetIds.forEach { appWidgetId -> appWidgetManager.updateAppWidget(appWidgetId, views) }
    }
}
