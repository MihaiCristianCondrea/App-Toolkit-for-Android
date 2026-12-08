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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.ui

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.actions.RefreshAppIconsWidgetAction

/**
 * Compatibility entry point, kept at the class name release 26.11.04 shipped. Glance stores an
 * action's class name in the widget's rendered `PendingIntent`, so a retry button drawn by that
 * release names this class until the widget is drawn again. It runs [RefreshAppIconsWidgetAction],
 * which the widget uses from this release on. Not used by new code.
 */
class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        RefreshAppIconsWidgetAction().onAction(context = context, glanceId = glanceId, parameters = parameters)
    }
}
