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

import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.LargeExtendedFloatingActionButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.AnimatedToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.fab.FabColor
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.fab.FabSize
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.fab.ToolkitFab
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.ButtonFeedback

/** One [ToolkitFab], in the Material 3 button its size and label call for. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ToolkitFloatingActionButton(
    fab: ToolkitFab,
    feedback: ButtonFeedback = ButtonFeedback(),
    /** False folds an extended button to its icon whatever [ToolkitFab.expanded] says. */
    expanded: Boolean = true,
) {
    val extended = fab.expanded && expanded
    val view = LocalView.current
    val haptics = LocalHapticFeedback.current
    var clickCount by remember { mutableIntStateOf(0) }
    val onClick = {
        clickCount++
        feedback.performClick(view = view, hapticFeedback = haptics)
        fab.onClick()
    }
    val containerColor = fab.color.containerColor()
    val modifier = Modifier.bounceClick()
    val iconSize = when (fab.size) {
        FabSize.Small, FabSize.Regular -> null
        FabSize.Medium -> FloatingActionButtonDefaults.MediumIconSize
        FabSize.Large -> FloatingActionButtonDefaults.LargeIconSize
    }
    val icon: @Composable () -> Unit = {
        AnimatedToolkitIcon(
            icon = fab.icon,
            clickCount = clickCount,
            // Material keeps an extended button's label out of accessibility, so the icon names the
            // button, expanded or folded; the description defaults to the label.
            contentDescription = fab.contentDescription,
            modifier = if (iconSize != null) Modifier.size(iconSize) else Modifier,
        )
    }
    val label = fab.label
    if (label == null) {
        when (fab.size) {
            FabSize.Small -> SmallFloatingActionButton(onClick, modifier, containerColor = containerColor, content = icon)
            FabSize.Regular -> FloatingActionButton(onClick, modifier, containerColor = containerColor, content = icon)
            FabSize.Medium -> MediumFloatingActionButton(onClick, modifier, containerColor = containerColor, content = icon)
            FabSize.Large -> LargeFloatingActionButton(onClick, modifier, containerColor = containerColor, content = icon)
        }
    } else {
        val text: @Composable () -> Unit = { Text(label) }
        when (fab.size) {
            FabSize.Small -> SmallExtendedFloatingActionButton(text, icon, onClick, modifier, extended, containerColor = containerColor)
            FabSize.Regular -> ExtendedFloatingActionButton(text, icon, onClick, modifier, extended, containerColor = containerColor)
            FabSize.Medium -> MediumExtendedFloatingActionButton(text, icon, onClick, modifier, extended, containerColor = containerColor)
            FabSize.Large -> LargeExtendedFloatingActionButton(text, icon, onClick, modifier, extended, containerColor = containerColor)
        }
    }
}

@Composable
private fun FabColor.containerColor(): Color = when (this) {
    FabColor.Primary -> MaterialTheme.colorScheme.primaryContainer
    FabColor.Secondary -> MaterialTheme.colorScheme.secondaryContainer
    FabColor.Tertiary -> MaterialTheme.colorScheme.tertiaryContainer
    FabColor.Surface -> MaterialTheme.colorScheme.surfaceContainerHigh
}
