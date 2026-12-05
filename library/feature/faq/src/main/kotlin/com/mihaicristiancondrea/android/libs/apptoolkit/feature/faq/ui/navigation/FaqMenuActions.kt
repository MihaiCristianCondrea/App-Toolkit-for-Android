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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.views.dropdowns.FaqScreenMenuActions
import org.koin.compose.koinInject

/**
 * Displays the help destination's app bar actions with saveable version dialog state.
 * Resolves the [BuildInfo] that `corePlatformModule` binds.
 */
@Composable
fun FaqMenuActions() {
    val buildInfo: BuildInfo = koinInject()
    var showDialog by rememberSaveable { mutableStateOf(value = false) }
    FaqScreenMenuActions(
        buildInfo = buildInfo,
        showDialog = showDialog,
        onShowDialogChange = { showDialog = it },
    )
}
