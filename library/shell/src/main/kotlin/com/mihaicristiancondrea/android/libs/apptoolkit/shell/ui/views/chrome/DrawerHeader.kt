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

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.IconFromSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.MediumHorizontalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph

/**
 * The app's mark and name at the top of a drawer. The mark is sized to the title's line height so
 * the pair stays balanced as the person scales their font, and keeps its own colours.
 */
@Composable
internal fun DrawerHeader(graph: ShellGraph) {
    val titleStyle = MaterialTheme.typography.titleLarge
    val logoSize = with(LocalDensity.current) { titleStyle.lineHeight.toDp() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(NavigationDrawerItemDefaults.ItemPadding)
            .padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.large,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        graph.appIcon?.let { logo ->
            IconFromSource(
                icon = logo,
                contentDescription = null,
                modifier = Modifier.size(logoSize),
                tint = Color.Unspecified,
            )
            MediumHorizontalSpacer()
        }
        Text(
            text = stringResource(graph.appTitle),
            style = titleStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}
