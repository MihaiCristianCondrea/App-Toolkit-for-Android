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

import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.AnimatedIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dropdowns.MoreOptionsMenu
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.DrawerEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.effects.rememberNavigationFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.labelAndIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationCallbacks

/**
 * The app bar's overflow button and menu, listing the graph's overflow entries. The button slides
 * in and out with the tab roots it belongs to.
 */
@Composable
internal fun OverflowMenu(
    entries: List<DrawerEntry>,
    callbacks: NavigationCallbacks,
    visible: Boolean,
    style: GeneralButtonStyle = GeneralButtonStyle.Text,
) {
    if (entries.isEmpty()) return
    val feedback = rememberNavigationFeedback(haptic = true)
    MoreOptionsMenu(visible = visible, style = style) { close ->
        entries.forEach { entry ->
            val (label, icon) = entry.labelAndIcon() ?: run {
                HorizontalDivider()
                return@forEach
            }
            DropdownMenuItem(
                text = { Text(stringResource(label)) },
                leadingIcon = {
                    AnimatedIcon(
                        icon = icon,
                        clickCount = 0,
                        contentDescription = null,
                        modifier = Modifier.size(size = MaterialTheme.size.medium),
                    )
                },
                onClick = {
                    feedback()
                    close()
                    callbacks.onEntryClick(entry)
                },
            )
        }
    }
}
