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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.adapters

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.util.Log
import androidx.annotation.ChecksSdkIntAtLeast

private const val CLIPBOARD_HELPER_LOG_TAG: String = "ClipboardHelper"

/**
 * [ClipboardWriter] backed by the system clipboard service. It keeps only the application
 * [Context], so it is safe to hold for the lifetime of the process.
 */
class SystemClipboardWriter(context: Context) : ClipboardWriter {

    private val appContext: Context = context.applicationContext

    @get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.TIRAMISU)
    override val confirmsCopies: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    override fun copyText(label: String, text: String, isSensitive: Boolean) {
        val copied: Boolean =
            appContext.copyTextToClipboard(label = label, text = text, isSensitive = isSensitive)
        check(copied) { "Clipboard rejected the copy for \"$label\"" }
    }
}

/**
 * Copies [text] to the clipboard. If [isSensitive] is true, the clipboard preview is obfuscated on
 * Android 13 and later.
 *
 * The write is deliberately not read back to confirm it. `ClipboardService` allows
 * `OP_WRITE_CLIPBOARD` without window focus ("Writing is allowed without focus.") but gates
 * `getPrimaryClip`/`getPrimaryClipDescription` behind `OP_READ_CLIPBOARD`, which requires focus and
 * returns null otherwise. A read-back therefore cannot tell a dropped write from a denied read, and
 * would report a copy that succeeded while unfocused as a failure.
 *
 * @return true when the clipboard accepted the write, false when the service is missing or threw.
 */
private fun Context.copyTextToClipboard(
    label: String,
    text: String,
    isSensitive: Boolean,
): Boolean {
    val clipboard = getSystemService(ClipboardManager::class.java)
    if (clipboard == null) {
        Log.w(CLIPBOARD_HELPER_LOG_TAG, "Clipboard service unavailable")
        return false
    }

    val clip = ClipData.newPlainText(label, text).apply {
        if (isSensitive) {
            description.extras = (description.extras ?: PersistableBundle()).apply {
                putBoolean(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        ClipDescription.EXTRA_IS_SENSITIVE
                    } else {
                        "android.content.extra.IS_SENSITIVE"
                    },
                    true
                )
            }
        }
    }

    return runCatching {
        clipboard.setPrimaryClip(clip)
        true
    }.getOrElse { t ->
        Log.w(CLIPBOARD_HELPER_LOG_TAG, "Failed to write clipboard", t)
        false
    }
}
