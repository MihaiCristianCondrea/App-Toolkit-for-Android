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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.views.modifiers

import androidx.compose.animation.EnterExitState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalBesideNavigation
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalBesideNavigationTitleMotion

/**
 * The modifier for the title of an app bar that stands in for the tab's beside the navigation:
 * the tabs' own bar, and the bar of the page the navigation opened. When one such destination
 * replaces another in place, the old title grows or shrinks into the new one, as a title changing
 * inside one bar does, instead of the new bar's title appearing at its own size.
 *
 * Use it on one title per bar at most, and not on a large bar, which draws its title twice.
 * Anywhere but beside the navigation it changes nothing.
 *
 * Only the drawing changes, never the layout. A shared transition would do the same, but it lays
 * out everything inside it twice, and lazy lists can crash in that second pass.
 */
@Composable
fun Modifier.besideNavigationTitle(): Modifier {
    val motion = LocalBesideNavigationTitleMotion.current ?: return this
    if (LocalBesideNavigation.current == null) return this
    val destination = LocalNavAnimatedContentScope.current.transition
    val arrives = destination.targetState == EnterExitState.Visible
    val replacing = destination.currentState != destination.targetState
    var ownWidth by remember { mutableIntStateOf(0) }
    LaunchedEffect(motion, arrives, ownWidth) {
        if (arrives && ownWidth > 0) motion.show(ownWidth.toFloat(), replacing)
    }
    return onSizeChanged { ownWidth = it.width }.drawWithContent {
        val shown = motion.shownWidth
        if (shown > 0f && (replacing || motion.isMoving)) {
            val fromStart = layoutDirection == LayoutDirection.Ltr
            clipRect(
                left = if (fromStart) 0f else size.width - shown,
                right = if (fromStart) shown else size.width,
            ) {
                this@drawWithContent.drawContent()
            }
        } else {
            drawContent()
        }
    }
}
