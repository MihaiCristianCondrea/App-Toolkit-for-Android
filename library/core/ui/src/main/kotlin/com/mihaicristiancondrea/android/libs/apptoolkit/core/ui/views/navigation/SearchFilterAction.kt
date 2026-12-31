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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton


/**
 * A filter or sort toggle for the end of a search field.
 *
 * It renders tonally while [active] and as text while it is not, which is what tells a person a
 * filter is still narrowing the results they are looking at. [visible] animates the whole control
 * in and out, for a filter that only applies to some of the content the screen can show.
 *
 * @param contentDescription Accessibility description of the toggle; defaults to "Sort by".
 * @param onClick Invoked when the toggle is clicked. Opening a menu and applying a filter directly
 *   are both callers' business; the toggle only reports the click.
 * @param modifier The [Modifier] applied to the toggle.
 * @param icon Drawn while the filter is not applied.
 * @param activeIcon Drawn while it is; defaults to [icon].
 * @param active Whether the filter is currently narrowing the results.
 * @param visible Whether the toggle is shown at all.
 */
@Composable
fun SearchFilterAction(
    onClick: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    activeIcon: ImageVector = icon,
    contentDescription: String = stringResource(id = R.string.sort_by),
    active: Boolean = false,
    visible: Boolean = true,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 120)) + scaleIn(
            initialScale = 0.88f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        ),
        exit = fadeOut(animationSpec = tween(durationMillis = 90)) +
            scaleOut(targetScale = 0.88f, animationSpec = tween(durationMillis = 90)),
    ) {
        GeneralButton(
            onClick = onClick,
            modifier = modifier,
            style = if (active) GeneralButtonStyle.Tonal else GeneralButtonStyle.Text,
            icon = IconSource.Vector(imageVector = if (active) activeIcon else icon),
            contentDescription = contentDescription,
            iconSize = ButtonDefaults.IconSize,
        )
    }
}
