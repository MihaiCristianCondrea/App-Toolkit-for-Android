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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.extensions

import android.content.Context
import android.widget.Toast
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.validators.isProbablyValidPackageName
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.ClipboardRepository

/**
 * Copies [packageName] and shows the "copied" toast, unless the system already confirms copies.
 *
 * Returns `false` without copying when [packageName] is not a plausible package name.
 *
 * @throws IllegalStateException when the clipboard rejects the write; no toast is shown then.
 */
internal fun Context.copyPackageName(
    clipboardRepository: ClipboardRepository,
    packageName: String,
): Boolean {
    if (!packageName.isProbablyValidPackageName()) return false

    clipboardRepository.copyText(
        label = getString(R.string.app_details_package_name_clip_label),
        text = packageName,
    )

    if (!clipboardRepository.confirmsCopies) {
        Toast.makeText(
            this,
            getString(R.string.app_details_package_name_copied),
            Toast.LENGTH_SHORT,
        ).show()
    }

    return true
}
