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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalContentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects.TransparentNavigationBarEffect

/**
 * The bar at the bottom of a page, with the actions for the whole page. Its colour reaches the edge
 * of the screen, behind the system navigation bar, and its [content] stays clear of that bar.
 *
 * Material's `BottomAppBar` does not fit here. It leaves out the insets the page's frame has already
 * consumed, so its buttons end up on the system navigation bar.
 *
 * @param bottomInset What covers the bottom of the page.
 * @param maxContentWidth The widest [content] gets, centred in a wider bar.
 */
@Composable
fun PageBottomBar(
    modifier: Modifier = Modifier,
    bottomInset: Dp = LocalContentPadding.current.calculateBottomPadding(),
    maxContentWidth: Dp = Dp.Unspecified,
    content: @Composable RowScope.() -> Unit,
) {
    TransparentNavigationBarEffect()
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(bottom = bottomInset), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.small),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}
