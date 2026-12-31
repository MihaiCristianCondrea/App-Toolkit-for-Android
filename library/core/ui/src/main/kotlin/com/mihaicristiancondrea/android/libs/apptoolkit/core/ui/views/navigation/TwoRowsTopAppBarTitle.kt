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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.transitions.textSwap

/**
 * Shared expanded and collapsed title content for Material 3 `TwoRowsTopAppBar`.
 *
 * The expanded title measures freely so larger fonts and two-line wrapping never clip, and carries
 * its own vertical padding because `TwoRowsTopAppBar` does not add bottom padding to the expanded
 * row. The collapsed title stays single-line with ellipsis so it never overlaps trailing actions.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TwoRowsTopAppBarTitle(
    title: String,
    expanded: Boolean,
    animateTitleChanges: Boolean = false,
) {
    val style = if (expanded) {
        MaterialTheme.typography.displaySmallEmphasized
    } else {
        MaterialTheme.typography.titleLargeEmphasized
    }
    val maxLines = if (expanded) 2 else 1
    val titleModifier = if (expanded) {
        Modifier
            .padding(
                top = MaterialTheme.spacing.small,
                bottom = MaterialTheme.spacing.large,
            )
            .animateContentSize()
    } else {
        Modifier.animateContentSize()
    }
    if (animateTitleChanges) {
        val motion = MaterialTheme.motionScheme
        AnimatedContent(
            targetState = title,
            transitionSpec = {
                motion.textSwap(initialScale = 0.96f, targetScale = 0.98f).using(sizeTransform = null)
            },
            label = if (expanded) "TopBarExpandedTitle" else "TopBarCollapsedTitle",
        ) { targetTitle ->
            Text(
                text = targetTitle,
                style = style,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = titleModifier,
            )
        }
    } else {
        Text(
            text = title,
            style = style,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = titleModifier,
        )
    }
}
