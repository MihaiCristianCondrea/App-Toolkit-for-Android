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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.style.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.analytics.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.analytics.logGa4Event

/**
 * Stateless preference row backed by Material 3 [ListItem], with Toolkit click feedback and
 * analytics. Supply display-ready text, with [title] meaningful on its own and [summary] adding
 * context.
 *
 * @param icon Any [ToolkitIcon]; an overload takes an [ImageVector].
 * @param ga4EventProvider Resolves analytics at click time, taking precedence over [ga4Event]
 * when it returns an event.
 */
@Composable
fun PreferenceItem(
    modifier: Modifier = Modifier,
    icon: ToolkitIcon? = null,
    title: String? = null,
    summary: String? = null,
    useIconContainer: Boolean = false,
    iconColor: Color? = null,
    iconContainerColor: Color? = null,
    enabled: Boolean = true,
    shapes: ListItemShapes = ListItemDefaults.shapes(
        shape = MaterialTheme.shapes.large,
    ),
    colors: ListItemColors = inheritedContentColors(),
    onClick: (() -> Unit)? = {},
    ga4Event: Ga4EventData? = null,
    ga4EventProvider: (() -> Ga4EventData?)? = null,
) {
    val telemetry = LocalTelemetry.current
    val hapticFeedback: HapticFeedback = LocalHapticFeedback.current
    val leadingContent: (@Composable () -> Unit)? = icon?.let {
        {
            PreferenceLeadingIcon(
                icon = it,
                useIconContainer = useIconContainer,
                iconColor = iconColor,
                iconContainerColor = iconContainerColor,
            )
        }
    }
    val supportingContent: (@Composable () -> Unit)? =
        if (title != null && summary != null) {
            { PreferenceSummaryText(text = summary) }
        } else {
            null
        }
    val mainContent: @Composable () -> Unit = {
        when {
            title != null -> PreferenceTitleText(text = title)
            summary != null -> PreferenceSummaryText(text = summary)
        }
    }

    if (onClick != null) {
        ListItem(
            onClick = {
                hapticFeedback.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.ContextClick)
                telemetry.logGa4Event(ga4EventProvider?.invoke() ?: ga4Event)
                onClick()
            },
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            shapes = shapes,
            colors = colors,
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(all = MaterialTheme.spacing.large),
            leadingContent = leadingContent,
            supportingContent = supportingContent,
            content = mainContent,
        )
    } else {
        ListItem(
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            shapes = shapes,
            colors = colors,
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(all = MaterialTheme.spacing.large),
            leadingContent = leadingContent,
            supportingContent = supportingContent,
            content = mainContent,
        )
    }
}

/** [PreferenceItem] with an [ImageVector] icon. */
@Composable
fun PreferenceItem(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    useIconContainer: Boolean = false,
    iconColor: Color? = null,
    iconContainerColor: Color? = null,
    enabled: Boolean = true,
    shapes: ListItemShapes = ListItemDefaults.shapes(
        shape = MaterialTheme.shapes.large,
    ),
    colors: ListItemColors = inheritedContentColors(),
    onClick: (() -> Unit)? = {},
    ga4Event: Ga4EventData? = null,
    ga4EventProvider: (() -> Ga4EventData?)? = null,
) {
    PreferenceItem(
        modifier = modifier,
        icon = ToolkitIcon.Vector(imageVector = icon),
        title = title,
        summary = summary,
        useIconContainer = useIconContainer,
        iconColor = iconColor,
        iconContainerColor = iconContainerColor,
        enabled = enabled,
        shapes = shapes,
        colors = colors,
        onClick = onClick,
        ga4Event = ga4Event,
        ga4EventProvider = ga4EventProvider,
    )
}

/** Transparent row colors that follow the parent's [LocalContentColor], as a plain row did. */
@Composable
private fun inheritedContentColors(): ListItemColors {
    val contentColor = LocalContentColor.current
    return ListItemDefaults.colors(
        containerColor = Color.Transparent,
        contentColor = contentColor,
        leadingContentColor = contentColor,
        trailingContentColor = contentColor,
        supportingContentColor = contentColor,
        disabledContainerColor = Color.Transparent,
    )
}
