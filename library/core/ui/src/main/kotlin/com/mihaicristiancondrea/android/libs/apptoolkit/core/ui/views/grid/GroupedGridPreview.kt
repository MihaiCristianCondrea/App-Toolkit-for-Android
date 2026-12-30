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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.grid

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.SnippetFolder
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.grid.GroupedGridItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Preview(showBackground = true)
@Composable
private fun GroupedGridPreview() {
    val items: ImmutableList<GroupedGridItem> = persistentListOf(
        GroupedGridItem(
            title = "Installed apps",
            icon = IconSource.Vector(imageVector = Icons.Outlined.Apps),
            subtitle = "12.4 GB",
            iconShape = MaterialShapes.Cookie9Sided.toShape(),
            onClick = {},
        ),
        GroupedGridItem(
            title = "Images",
            icon = IconSource.Vector(imageVector = Icons.Outlined.Image),
            subtitle = "3.1 GB",
            iconShape = MaterialShapes.Flower.toShape(),
            onClick = {},
        ),
        GroupedGridItem(
            title = "Music",
            icon = IconSource.Vector(imageVector = Icons.Outlined.MusicNote),
            subtitle = "820 MB",
            iconShape = MaterialShapes.Gem.toShape(),
            onClick = {},
        ),
        GroupedGridItem(
            title = "Documents",
            icon = IconSource.Vector(imageVector = Icons.Outlined.SnippetFolder),
            subtitle = "216 MB",
            iconShape = MaterialShapes.Cookie12Sided.toShape(),
            onClick = {},
        ),
        GroupedGridItem(
            title = "Downloads",
            icon = IconSource.Vector(imageVector = Icons.Outlined.Download),
            subtitle = "94 MB",
            onClick = {},
        ),
    )

    MaterialTheme {
        GroupedGrid(
            items = items,
            modifier = Modifier.padding(all = MaterialTheme.spacing.large),
        )
    }
}
