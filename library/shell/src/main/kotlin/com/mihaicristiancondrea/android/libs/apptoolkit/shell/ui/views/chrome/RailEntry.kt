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
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.AnimatedIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.DrawerEntry
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.effects.rememberNavigationFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.currentBadge
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.extensions.labelAndIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationCallbacks
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.views.modifiers.revealWhenSelected

@Composable
internal fun RailLabel(label: Int) {
    Text(stringResource(label), maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun RailEntry(
    entry: DrawerEntry,
    expanded: Boolean,
    modifier: Modifier,
    callbacks: NavigationCallbacks,
    selected: Boolean,
) {
    val (fullLabel, icon) = entry.labelAndIcon() ?: return
    val label = if (expanded) fullLabel else entry.shortLabel ?: fullLabel
    val feedback = rememberNavigationFeedback(haptic = false)
    var clicks by remember(entry) { mutableIntStateOf(0) }
    WideNavigationRailItem(
        selected = selected,
        onClick = {
            if (!selected) clicks++
            feedback()
            callbacks.onEntryClick(entry)
        },
        icon = {
            val railIcon: @Composable () -> Unit = {
                AnimatedIcon(
                    icon = icon,
                    clickCount = clicks,
                    contentDescription = null,
                    modifier = Modifier
                        .size(size = MaterialTheme.size.medium)
                        .bounceClick(),
                )
            }
            val badge = entry.currentBadge()
            if (badge != null) BadgedBox(badge = { TabBadge(badge) }) { railIcon() } else railIcon()
        },
        label = { RailLabel(label) },
        railExpanded = expanded,
        modifier = modifier.revealWhenSelected(selected),
    )
}
