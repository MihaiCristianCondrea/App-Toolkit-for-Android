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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.views.chrome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.DrawerEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.SettingsScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.currentBadge
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.labelAndIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.opens
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationCallbacks

@Composable
internal fun DrawerEntryRow(entry: DrawerEntry, callbacks: NavigationCallbacks, selected: Boolean) {
    val (label, icon) = entry.labelAndIcon() ?: return
    val rowModifier = if (entry.opens(SettingsScreen)) {
        Modifier.testTag("shell_drawer_settings")
    } else {
        Modifier
    }
    DrawerRow(
        label = label,
        icon = icon,
        selected = selected,
        badge = entry.currentBadge(),
        onClick = { callbacks.onEntryClick(entry) },
        modifier = rowModifier,
    )
}
