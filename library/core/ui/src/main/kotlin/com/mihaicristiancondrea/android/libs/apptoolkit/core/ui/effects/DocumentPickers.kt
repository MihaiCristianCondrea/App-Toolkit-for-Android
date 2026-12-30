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

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R

/**
 * Lets a person choose where to save a file, such as a backup, in Android's own picker. Needs no
 * permission. Write what the file holds with `DocumentRepository.writeText`.
 *
 * On a device without a picker, a toast says that no app can open it.
 *
 * @param mimeType What the file is, such as `application/json`.
 * @param onCancel Nothing was chosen.
 * @param onCreated The new, empty file, or an existing one the person chose to replace.
 * @return Opens the picker with a suggested file name, extension included.
 */
@Composable
fun rememberDocumentExport(
    mimeType: String,
    onCancel: () -> Unit = {},
    onCreated: (Uri) -> Unit,
): (fileName: String) -> Unit {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mimeType)) { uri ->
        if (uri == null) onCancel() else onCreated(uri)
    }
    return { fileName -> picker.launchOrNotify(context = context, input = fileName, onUnavailable = onCancel) }
}

/**
 * Lets a person choose a file to import in Android's own picker. Needs no permission. Read it with
 * `DocumentRepository.readText`, and expect any content: a file's type says little about it.
 *
 * On a device without a picker, a toast says that no app can open it.
 *
 * @param mimeTypes The types to choose from, such as `application/json`. Android 8 and 9 do not
 * know some of them and would show every such file greyed out, so there the picker offers all files.
 * @param onCancel Nothing was chosen.
 * @param onPicked The chosen file.
 * @return Opens the picker.
 */
@Composable
fun rememberDocumentImport(
    vararg mimeTypes: String,
    onCancel: () -> Unit = {},
    onPicked: (Uri) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) onCancel() else onPicked(uri)
    }
    return {
        val areKnown = mimeTypes.all { '*' in it || MimeTypeMap.getSingleton().hasMimeType(it) }
        picker.launchOrNotify(
            context = context,
            input = if (areKnown) arrayOf(*mimeTypes) else arrayOf("*/*"),
            onUnavailable = onCancel,
        )
    }
}

private fun <I> ActivityResultLauncher<I>.launchOrNotify(
    context: Context,
    input: I,
    onUnavailable: () -> Unit,
) {
    try {
        launch(input)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.no_app_can_open, Toast.LENGTH_SHORT).show()
        onUnavailable()
    }
}
