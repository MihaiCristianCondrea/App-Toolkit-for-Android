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


package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar

import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.CustomSnackbarVisuals

/**
 * Hosts snackbars using [MessageSnackbar] by default.
 * A screen can supply its own content through [CustomSnackbarVisuals.content].
 *
 * @param snackbarState State that holds the current snackbar data.
 * @param modifier Modifier applied to the [SnackbarHost].
 */
@Composable
fun DefaultSnackbarHost(snackbarState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = snackbarState, modifier = modifier) { snackbarData: SnackbarData ->
        val custom = (snackbarData.visuals as? CustomSnackbarVisuals)?.content
        if (custom != null) custom(snackbarData) else MessageSnackbar(data = snackbarData)
    }
}
