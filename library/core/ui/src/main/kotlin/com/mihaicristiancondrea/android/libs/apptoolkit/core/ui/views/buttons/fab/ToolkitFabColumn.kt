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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.fab.ToolkitFab
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.ToolkitFabConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.buttons.ButtonFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.states.FabScrollBehavior

/**
 * Draws [fabs] as a column at the bottom end of the screen, top to bottom in list order, so the
 * last one, normally the screen's main action, sits in the corner. Each scales in and out on its
 * own as it appears, disappears or changes [ToolkitFab.visible].
 *
 * The Toolkit's scaffolds call this for the buttons a destination or a screen declares; call it
 * directly only in a scaffold of your own.
 *
 * @param expanded False folds every extended button to its icon, as the Toolkit's scaffolds do while
 * content scrolls toward its end (see [FabScrollBehavior]); a button's own [ToolkitFab.expanded]
 * still applies.
 */
@Composable
fun ToolkitFabColumn(
    fabs: List<ToolkitFab>,
    modifier: Modifier = Modifier,
    spacing: Dp = MaterialTheme.spacing.large,
    feedback: ButtonFeedback = ButtonFeedback(),
    expanded: Boolean = true,
) {
    if (fabs.isEmpty()) return
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(spacing, Alignment.Bottom),
    ) {
        fabs.forEach { fab ->
            key(fab.id) {
                AnimatedVisibility(
                    visible = fab.visible,
                    enter = scaleIn(transformOrigin = ToolkitFabConstants.TRANSFORM_ORIGIN) + fadeIn(),
                    exit = scaleOut(transformOrigin = ToolkitFabConstants.TRANSFORM_ORIGIN) + fadeOut(),
                ) {
                    ToolkitFloatingActionButton(fab, feedback, expanded = expanded)
                }
            }
        }
    }
}
