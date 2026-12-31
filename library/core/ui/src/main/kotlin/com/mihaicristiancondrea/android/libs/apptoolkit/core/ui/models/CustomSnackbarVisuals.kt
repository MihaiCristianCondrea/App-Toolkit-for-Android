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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models

import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.runtime.Composable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource

/**
 * What the Toolkit's snackbar shows: Material's [androidx.compose.material3.SnackbarVisuals] with an
 * error state, an icon, colours and content of its own.
 *
 * @property isError Whether the message reports a failure, drawn in the error colours.
 * @property icon Drawn before the message.
 * @property colors Replace the colours of the snackbar's [style].
 * @property content Draws this snackbar instead of the Toolkit's, for a screen that wants its own.
 * It receives the snackbar's data, to perform its action or dismiss it.
 */
data class CustomSnackbarVisuals(
    override val message: String,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = false,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    val isError: Boolean = false,
    val icon: IconSource? = null,
    val colors: MessageSnackbarColors? = null,
    val content: (@Composable (SnackbarData) -> Unit)? = null,
) : SnackbarVisuals {
    /** The look [isError] picks. */
    val style: MessageSnackbarStyle
        get() = if (isError) MessageSnackbarStyle.Error else MessageSnackbarStyle.Normal
}
