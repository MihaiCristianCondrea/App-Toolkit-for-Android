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
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.buttons.ButtonFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.transitions.textSwap
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR

/**
 * The app bar of an app's main screen: a menu button, an optional title and actions.
 *
 * The Support entry of its "More options" menu shows only when the host passes [onSupportClick], so
 * this module needs no support feature.
 *
 * @param centerTitle Whether the title is centred in the bar instead of beside the menu button.
 * @param showSupportAction Whether the Support entry shows when [onSupportClick] is given.
 * @param actions The destination's own actions.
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
                    icon = IconSource.Vector(imageVector = it),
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
