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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.views.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dialogs.BasicAlertDialog
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.sections.InfoMessageSection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences.RadioButtonPreferenceItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.MediumVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.DialogContentSizing
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.models.StartupDestination
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.display.ui.views.modifiers.dialogContentHeight
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * Lets the person pick the page the app opens on, from the host's startup destinations.
 *
 * The caller owns persistence of the confirmed selection.
 *
 * @param destinations The places the app can open on, in the order to list them.
 * @param currentRoute The stored route; the first destination is selected while it is blank.
 * @param onDismiss Invoked when the dialog is dismissed or confirmed.
 * @param onStartupSelected Invoked with the confirmed route.
 * @param sizing Wraps the option list by default; a bounded size suits a longer list.
 */
@Composable
internal fun SelectStartupScreenAlertDialog(
    destinations: List<StartupDestination>,
    currentRoute: String,
    onDismiss: () -> Unit,
    onStartupSelected: (String) -> Unit,
    sizing: DialogContentSizing = DialogContentSizing.WrapContent,
) {
    val options: ImmutableList<StartupDestination> = remember(key1 = destinations) { destinations.toImmutableList() }

    val initialRoute = currentRoute.ifBlank { options.firstOrNull()?.route.orEmpty() }
    val selectedPageState = rememberSaveable(initialRoute) { mutableStateOf(value = initialRoute) }
    var selectedPage by selectedPageState

    BasicAlertDialog(
        onDismiss = onDismiss,
        onConfirm = {
            onStartupSelected(selectedPage)
            onDismiss()
        },
        icon = Icons.Outlined.Home,
        showDismissButton = false,
        confirmButtonText = stringResource(id = CoreUiR.string.done_button_content_description),
        title = stringResource(id = R.string.startup_page),
        content = {
            SelectStartupScreenAlertDialogContent(
                selectedPage = selectedPage,
                onSelectedPageChange = { selected -> selectedPage = selected },
                destinations = options,
                sizing = sizing,
            )
        },
    )
}

/**
 * Displays the startup destination option radio list inside [SelectStartupScreenAlertDialog].
 *
 * @param selectedPage Currently selected route value.
 * @param onSelectedPageChange Invoked with the newly selected route value.
 * @param destinations The routes to offer, each with its label.
 * @param sizing Height constraint applied to the dialog body.
 */
@Composable
internal fun SelectStartupScreenAlertDialogContent(
    selectedPage: String,
    onSelectedPageChange: (String) -> Unit,
    destinations: ImmutableList<StartupDestination>,
    sizing: DialogContentSizing = DialogContentSizing.WrapContent,
) {
    val count = destinations.size

    Column(
        modifier = Modifier.dialogContentHeight(sizing = sizing),
    ) {
        Text(text = stringResource(id = R.string.dialog_startup_subtitle))
        Box(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            LazyColumn(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(space = ListItemDefaults.SegmentedGap),
            ) {
                items(count = count) { index ->
                    val destination: StartupDestination = destinations[index]
                    RadioButtonPreferenceItem(
                        text = stringResource(id = destination.label),
                        selected = selectedPage == destination.route,
                        shapes = PreferenceItemDefaults.segmentedShapes(
                            index = index,
                            count = count,
                        ),
                        onSelect = { onSelectedPageChange(destination.route) },
                    )
                }
            }
        }
        MediumVerticalSpacer()
        InfoMessageSection(message = stringResource(id = R.string.dialog_info_startup))
    }
}
