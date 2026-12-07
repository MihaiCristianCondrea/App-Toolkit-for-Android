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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.shareApp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.HelpScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.R as DesignSystemR
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.R as NavigationR

/**
 * The entries every Toolkit app ends its drawer with, in this order: Settings, Help and feedback,
 * Updates and Share. They go in the drawer's footer, so they stay at the bottom edge after
 * anything the app lists, whatever order it lists it in.
 *
 * ```
 * drawer {
 *     link(LibraryRoute, R.string.library, IconSource.Vector(Icons.Outlined.VideoLibrary))
 *     toolkitFooter(onShowUpdates = { showChangelog = true })
 * }
 * ```
 *
 * @param onShowUpdates Shows what is new, typically the changelog dialog of
 * `:library:feature:changelog`. Null leaves Updates out.
 */
fun DrawerBuilder.toolkitFooter(onShowUpdates: (() -> Unit)?) {
    footer {
        settings()
        link(
            key = HelpScreen,
            label = NavigationR.string.help_and_feedback,
            icon = IconSource.Vector(Icons.AutoMirrored.Outlined.HelpOutline),
        )
        if (onShowUpdates != null) {
            action(
                label = NavigationR.string.updates,
                icon = IconSource.Vector(Icons.AutoMirrored.Outlined.EventNote),
            ) {
                onShowUpdates()
            }
        }
        action(
            label = NavigationR.string.share,
            icon = IconSource.AnimatedVector(DesignSystemR.drawable.anim_share),
            // GA4's recommended share event. Android's share sheet does not say whether a share was
            // sent, so it counts the intent to share.
            analyticsEvent = AnalyticsEvent(
                name = "share",
                params = mapOf(
                    "method" to AnalyticsValue.Str("share_sheet"),
                    "content_type" to AnalyticsValue.Str("app"),
                ),
            ),
        ) { context ->
            context.shareApp(shareMessageFormat = NavigationR.string.summary_share_message)
        }
    }
}
