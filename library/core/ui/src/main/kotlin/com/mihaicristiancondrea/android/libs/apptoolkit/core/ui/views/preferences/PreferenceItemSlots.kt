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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.colorscheme.darken
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.ToolkitIconContent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

@Composable
internal fun PreferenceTitleText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun PreferenceSummaryText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** Leading icon of a row with a trailing switch or checkbox. */
@Composable
internal fun ControlRowLeadingIcon(imageVector: ImageVector) {
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        modifier = Modifier.padding(end = MaterialTheme.spacing.largeIncreased),
    )
}

/**
 * Leading icon of a preference row. The end padding widens ListItem's 12 dp leading gap to the
 * 16 dp the rows have always had between icon and text.
 */
@Composable
internal fun PreferenceLeadingIcon(
    icon: ToolkitIcon,
    useIconContainer: Boolean,
    iconColor: Color?,
    iconContainerColor: Color?,
) {
    val gapModifier = Modifier.padding(end = MaterialTheme.spacing.extraSmall)
    if (useIconContainer) {
        val containerColor = iconContainerColor ?: MaterialTheme.colorScheme.secondaryContainer
        val tint = if (iconColor == null && iconContainerColor == null) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            iconColor ?: containerColor.darken(factor = 0.6f)
        }

        Surface(
            modifier = gapModifier.size(size = MaterialTheme.size.extraLarge),
            shape = CircleShape,
            color = containerColor,
        ) {
            Box(contentAlignment = Alignment.Center) {
                ToolkitIconContent(
                    icon = icon,
                    contentDescription = null,
                    modifier = Modifier.size(size = MaterialTheme.size.medium),
                    tint = tint,
                )
            }
        }
    } else {
        ToolkitIconContent(
            icon = icon,
            contentDescription = null,
            modifier = gapModifier.size(size = MaterialTheme.size.medium),
        )
    }
}
