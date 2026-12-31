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

import android.content.Context
import android.content.pm.PackageManager
import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.ui.extensions.openAppInfoSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.PermissionRequestConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.states.AccessRequest

/**
 * Remembers a request for [permissions] that a screen cannot work without, such as the camera of a
 * scanner. The app declares them in its manifest.
 *
 * Android stops showing its dialog once a person has refused it twice, and answers every later
 * request with a refusal nobody sees. The request notices that and opens the app's settings page
 * instead, so its button never does nothing. For a permission a screen can do without, such as the
 * one for notifications, use [rememberNotificationPermissionRequest].
 *
 * @param permissions The permissions asked for together. The access is granted once all of them are.
 * @param onResult Whether the app has the access, once a request has finished: the dialog closed,
 * or the person came back from the settings.
 */
@Composable
fun rememberPermissionRequest(
    vararg permissions: String,
    onResult: (isGranted: Boolean) -> Unit = {},
): AccessRequest {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val isGranted: Context.() -> Boolean = {
        permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }
    }
    val granted = remember { mutableStateOf(context.isGranted()) }
    val isRefusedForGood = rememberSaveable { mutableStateOf(false) }
    var opensSettingsOnResume by rememberSaveable { mutableStateOf(false) }
    var askedAt by remember { mutableLongStateOf(0L) }
    val openSettings = rememberSettingsRequest(
        granted = granted,
        isGranted = isGranted,
        openSettings = { openAppInfoSettings() },
        onResult = onResult,
    )

    val dialog = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted.value = context.isGranted()
        isRefusedForGood.value = !granted.value && activity != null &&
            permissions.none { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) }
        val isSilent = SystemClock.elapsedRealtime() - askedAt < PermissionRequestConstants.SILENT_ANSWER_MILLIS
        if (isRefusedForGood.value && isSilent) opensSettingsOnResume = true else onResult(granted.value)
    }

    LifecycleResumeEffect(context) {
        if (opensSettingsOnResume) {
            opensSettingsOnResume = false
            openSettings()
        }
        onPauseOrDispose {}
    }

    return rememberAccessRequest(granted = granted, settings = isRefusedForGood) {
        if (isRefusedForGood.value || context.isGranted()) {
            openSettings()
        } else {
            askedAt = SystemClock.elapsedRealtime()
            dialog.launch(arrayOf(*permissions))
        }
    }
}

/**
 * Remembers a request for an access that only a page of Android's settings grants, such as usage
 * access or access to all files.
 *
 * Google Play wants most of these explained right before the page opens, so call
 * [AccessRequest.request] from the button beside that explanation.
 *
 * @param isGranted Reads the access. It runs on the main thread when the screen opens and resumes.
 * @param openSettings Opens the page and tells whether the device has one.
 * @param onResult Whether the app has the access, once the person came back from the page.
 */
@Composable
fun rememberSettingsAccessRequest(
    isGranted: Context.() -> Boolean,
    openSettings: Context.() -> Boolean,
    onResult: (isGranted: Boolean) -> Unit = {},
): AccessRequest {
    val context = LocalContext.current
    val granted = remember { mutableStateOf(context.isGranted()) }
    return rememberAccessRequest(
        granted = granted,
        settings = remember { mutableStateOf(true) },
        ask = rememberSettingsRequest(granted, isGranted, openSettings, onResult),
    )
}

/** One [AccessRequest] for as long as the screen shows, which always asks the latest [ask]. */
@Composable
private fun rememberAccessRequest(
    granted: MutableState<Boolean>,
    settings: MutableState<Boolean>,
    ask: () -> Unit,
): AccessRequest {
    val currentAsk by rememberUpdatedState(ask)
    return remember { AccessRequest(granted = granted, settings = settings, ask = { currentAsk() }) }
}

/**
 * Opens the settings, keeps [granted] true to them, and reports once the person is back. It
 * remembers that a page is open, since Android may close the app when a permission changes there.
 *
 * A caller that opens the page as its screen resumes does so in an effect after this call. This
 * one has run by then, so it does not take that resume for the person's return.
 */
@Composable
private fun rememberSettingsRequest(
    granted: MutableState<Boolean>,
    isGranted: Context.() -> Boolean,
    openSettings: Context.() -> Boolean,
    onResult: (isGranted: Boolean) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val currentIsGranted by rememberUpdatedState(isGranted)
    val currentOnResult by rememberUpdatedState(onResult)
    var isInSettings by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(context) {
        granted.value = currentIsGranted(context)
        if (isInSettings) {
            isInSettings = false
            currentOnResult(granted.value)
        }
        onPauseOrDispose {}
    }

    return {
        granted.value = context.isGranted()
        isInSettings = !granted.value && context.openSettings()
        if (!isInSettings) onResult(granted.value)
    }
}
