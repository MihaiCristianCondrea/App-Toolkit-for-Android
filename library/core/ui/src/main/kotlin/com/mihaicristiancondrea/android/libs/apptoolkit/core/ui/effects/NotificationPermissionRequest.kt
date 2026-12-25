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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Asks for permission to post notifications at the moment a feature needs it, such as a reminder being
 * switched on. It shows nothing when the permission is granted, or before Android 13, which has none.
 * The app declares `POST_NOTIFICATIONS` in its manifest.
 *
 * @param onResult Whether the app may post now. A person can refuse, and Android stops asking after
 * two refusals.
 * @return The request, to call from a click.
 */
@Composable
fun rememberNotificationPermissionRequest(onResult: (isGranted: Boolean) -> Unit = {}): () -> Unit {
    val currentOnResult by rememberUpdatedState(onResult)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return { currentOnResult(true) }

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { currentOnResult(it) }
    return {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            currentOnResult(true)
        } else {
            try {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } catch (_: ActivityNotFoundException) {
                currentOnResult(false)
            }
        }
    }
}
