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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.ToolSearchConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.effects.rememberSearchLook
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.extensions.magnifyingGlass
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toWorkspaceToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.KitShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.TileIconBadge

/**
 * A magnifying glass that looks at the tools to its left and right and rests on the empty place
 * between them. The tools are drawn once: faded behind the glass, and enlarged inside it.
 */
@Composable
internal fun ToolSearchPicture(modifier: Modifier = Modifier) {
    val look = rememberSearchLook()
    val tools = rememberGraphicsLayer()
    val fadedTools = rememberGraphicsLayer()
    val background = MaterialTheme.colorScheme.surfaceContainerHighest
    val frame = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(192.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(background)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        SearchedTools(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    tools.record { this@drawWithContent.drawContent() }
                    fadedTools.record { drawLayer(tools) }
                    fadedTools.alpha = 0.6f
                    drawLayer(fadedTools)
                },
        )
        EmptyPlace()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val drawGlass = magnifyingGlass(tools = tools, background = background, frame = frame)
                    onDrawBehind { drawGlass(look.value * 76.dp.toPx()) }
                },
        )
    }
}

/** The tools in rows that run past the sides of the picture, 76 dp from one to the next. */
@Composable
private fun SearchedTools(modifier: Modifier = Modifier) {
    val rows = remember {
        ToolSearchConstants.PICTURE_ROWS.map { row -> row.map { id -> id?.toWorkspaceToolkitTile() } }
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.wrapContentWidth(unbounded = true),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                row.forEach { tool ->
                    if (tool == null) {
                        EmptyPlace()
                    } else {
                        TileIconBadge(icon = tool.icon, accent = tool.accent, size = 56.dp, iconSize = 26.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPlace() {
    Box(
        modifier = Modifier
            .size(56.dp)
            .background(color = MaterialTheme.colorScheme.surface, shape = KitShape.Cookie12),
    )
}
