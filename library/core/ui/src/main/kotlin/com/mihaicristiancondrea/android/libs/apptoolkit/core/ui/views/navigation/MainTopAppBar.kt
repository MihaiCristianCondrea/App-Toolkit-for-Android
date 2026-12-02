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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.ButtonFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR

/**
 * A top app bar for the main screen of the application.
 *
 * It includes the application title, a navigation icon, and route-specific actions.
 * The "Support Us" overflow item is rendered only when the host supplies [onSupportClick], so this
 * module stays free of any dependency on a support feature. Hosts can disable that action entirely
 * and provide their destination's own actions instead. The navigation icon's action is
 * configurable.
 *
 * @param title is the optional title that can be provided by the host app
 * @param centerTitle Whether the title is centered in the bar. Off by default, which keeps the
 * Material small top app bar; on, the bar becomes a centre-aligned one instead.
 * @param navigationIcon The [ImageVector] to be displayed as the navigation icon.
 * @param onNavigationIconClick A lambda to be executed when the navigation icon is clicked.
 * @param onSupportClick Host callback that opens Support. The overflow action is hidden when it
 * is null, so hosts without a support surface get no dead menu entry.
 * @param showSupportAction Whether to render the Support overflow action when a callback exists.
 * @param actions Additional destination-owned app bar actions.
 * @param scrollBehavior A [TopAppBarScrollBehavior] to be applied to the top app bar,
 * which defines its behavior when content is scrolled.
 * @param navigationButtonStyle Button style for the navigation icon; defaults to standard icon button ([GeneralButtonStyle.Text]).
 * @param supportActionStyle Button style for the Support overflow action; defaults to standard icon button ([GeneralButtonStyle.Text]).
 */
@Composable
fun MainTopAppBar(
    title: String = stringResource(id = CommonR.string.app_name),
    navigationIcon: ImageVector?,
    onNavigationIconClick: () -> Unit,
    centerTitle: Boolean = false,
    onSupportClick: (() -> Unit)? = null,
    showSupportAction: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    navigationButtonStyle: GeneralButtonStyle = GeneralButtonStyle.Text,
    supportActionStyle: GeneralButtonStyle = GeneralButtonStyle.Text,
) {
    val titleSlot: @Composable () -> Unit = {
        val motion = MaterialTheme.motionScheme
        AnimatedContent(
            targetState = title,
            transitionSpec = { motion.textSwap() },
            label = "MainTopAppBarTitleAnimation",
        ) { targetTitle ->
            Text(
                text = targetTitle,
                modifier = Modifier.animateContentSize(),
            )
        }
    }

    val navigationSlot: @Composable () -> Unit = {
        navigationIcon?.let {
            Box(
                modifier = Modifier.padding(
                    start = MaterialTheme.spacing.small,
                    end = MaterialTheme.spacing.extraSmall,
                ),
            ) {
                AnimatedIconButtonDirection(
                    icon = ToolkitIcon.Vector(imageVector = it),
                    contentDescription = stringResource(id = R.string.go_back),
                    onClick = onNavigationIconClick,
                    style = navigationButtonStyle,
                    containerColor = if (navigationButtonStyle == GeneralButtonStyle.Tonal) {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    } else {
                        null
                    },
                    feedback = ButtonFeedback(hapticFeedbackType = null),
                )
            }
        }
    }

    val actionsSlot: @Composable RowScope.() -> Unit = {
        if (showSupportAction && onSupportClick != null) {
            SupportMenuAction(
                onSupportClick = onSupportClick,
                style = supportActionStyle,
            )
        }
        actions()
    }

    if (centerTitle) {
        CenterAlignedTopAppBar(
            title = titleSlot,
            navigationIcon = navigationSlot,
            actions = actionsSlot,
            scrollBehavior = scrollBehavior,
            windowInsets = windowInsets,
        )
    } else {
        TopAppBar(
            title = titleSlot,
            navigationIcon = navigationSlot,
            actions = actionsSlot,
            scrollBehavior = scrollBehavior,
            windowInsets = windowInsets,
        )
    }
}
