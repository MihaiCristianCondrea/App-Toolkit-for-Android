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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource

/**
 * One row of the navigation drawer, or of the rail once it holds more than the tabs, or of the
 * app bar's overflow menu.
 *
 * The drawer lists what the tabs do not: destinations opened as pages and one-off actions such as
 * sharing the app. A [Spacer] splits the list in two and pins everything after it to the bottom
 * edge, the way the drawers of Google's apps keep Settings and Help at the foot.
 */
@Immutable
sealed interface DrawerEntry {
    /**
     * Opens [key]. Like a tab, it can show [badge], a fixed label, or [badgeText], read in
     * composition so it follows state such as the number of items in a trash. Either one returning
     * null shows no badge, and an empty string shows a dot.
     */
    @Immutable
    class Link(
        val key: NavKey,
        @param:StringRes val label: Int,
        val icon: IconSource,
        @param:StringRes override val shortLabel: Int? = null,
        val badge: String? = null,
        val badgeText: (@Composable () -> String?)? = null,
    ) : DrawerEntry {
        init {
            require(badge == null || badgeText == null) { "A link takes a badge or a badgeText, not both." }
        }
    }

    /**
     * Runs [onClick] instead of navigating, for entries such as Share that leave the app. The shell
     * reports [analyticsEvent], when there is one, as the entry is tapped; a link needs none, since
     * the page it opens reports its own screen view.
     */
    @Immutable
    class Action(
        @param:StringRes val label: Int,
        val icon: IconSource,
        val onClick: (Context) -> Unit,
        @param:StringRes override val shortLabel: Int? = null,
        val analyticsEvent: AnalyticsEvent? = null,
    ) : DrawerEntry

    /** Splits the entries in two and pins those after it to the bottom edge. A divider in a menu. */
    data object Spacer : DrawerEntry {
        override val shortLabel: Int? = null
    }

    /** A shorter label for the collapsed rail, where the full one would be cut off. */
    @get:StringRes
    val shortLabel: Int?
}
