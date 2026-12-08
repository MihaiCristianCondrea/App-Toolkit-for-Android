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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.AppTheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.ProvideTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.views.screens.PermissionInfoScreen

/**
 * The page Android's permission manager and privacy dashboard open to explain why the app uses
 * its permissions, from the information icon beside the app (`VIEW_PERMISSION_USAGE` and
 * `VIEW_PERMISSION_USAGE_FOR_PERIOD`). It shows [PermissionInfoScreen]: every permission in the
 * installed manifest, grouped by protection level.
 *
 * It is declared in this module's manifest, so every app that includes the module gets the icon
 * without declaring anything. Only the system can start it: it requires
 * `android.permission.START_VIEW_PERMISSION_USAGE`, which only the permission controller holds.
 * An app replaces it by declaring this activity's name with `tools:node="remove"` and an activity
 * of its own for the two actions.
 *
 * It opens over the system's settings, in their task, because its task affinity is empty. The back
 * arrow and system back both finish it, which returns there. Routing the intent to the app's main
 * activity instead would bring the app's own task forward (or, for a `singleTask` activity, push
 * the page onto whatever the person had open), and back would then stay in the app.
 *
 * It draws edge to edge under the app's stored appearance through [AppTheme], and needs only this
 * module's Koin bindings plus the appearance and telemetry bindings every Toolkit app has. It is an
 * [AppCompatActivity] so the per-app language applies on Android versions before 13.
 */
class PermissionsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ProvideTelemetry {
                AppTheme {
                    PermissionInfoScreen(onBack = ::finish)
                }
            }
        }
    }
}
