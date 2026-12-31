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

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.AnimatedIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.effects.rememberNavigationFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.views.modifiers.revealWhenSelected

/** One drawer row, as the Toolkit's drawers draw it: animated icon, click sound, press bounce. */
@Composable
internal fun DrawerRow(
    label: Int,
    icon: IconSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedIcon: IconSource = icon,
    selected: Boolean = false,
    badge: String? = null,
) {
    val feedback = rememberNavigationFeedback(haptic = false)
    var clicks by remember(label) { mutableIntStateOf(0) }
    NavigationDrawerItem(
        label = { Text(stringResource(label)) },
        selected = selected,
        onClick = {
            if (!selected) clicks++
            feedback()
            onClick()
        },
        icon = {
            AnimatedIcon(
                icon = icon,
                selectedIcon = selectedIcon,
                selected = selected,
                clickCount = clicks,
                contentDescription = null,
                modifier = Modifier.size(size = MaterialTheme.size.medium),
            )
        },
        badge = badge?.let { text -> { TabBadge(text) } },
        modifier = modifier
            .revealWhenSelected(selected)
            .padding(NavigationDrawerItemDefaults.ItemPadding)
            .bounceClick(),
    )
}
