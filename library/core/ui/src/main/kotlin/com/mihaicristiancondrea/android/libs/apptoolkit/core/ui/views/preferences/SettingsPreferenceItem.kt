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
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.logGa4Event
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.componentEntrance

/**
 * Segmented preference row backed by Material 3 [SegmentedListItem], with Toolkit click feedback
 * and analytics. Pass [PreferenceItemDefaults.segmentedShapes] for grouped lists.
 */
@Composable
fun SettingsPreferenceItem(
    modifier: Modifier = Modifier,
    icon: IconSource? = null,
    title: String? = null,
    summary: String? = null,
    useIconContainer: Boolean = false,
    iconColor: Color? = null,
    iconContainerColor: Color? = null,
    enabled: Boolean = true,
    shapes: ListItemShapes = PreferenceItemDefaults.segmentedShapes(index = 0, count = 1),
    colors: ListItemColors = PreferenceItemDefaults.colors(),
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
        SegmentedListItem(
            onClick = {
                hapticFeedback.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.ContextClick)
                telemetry.logGa4Event(ga4EventProvider?.invoke() ?: ga4Event)
                onClick()
            },
            shapes = shapes,
            modifier = modifier
                .componentEntrance()
                .fillMaxWidth(),
            enabled = enabled,
            colors = colors,
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(all = MaterialTheme.spacing.large),
            leadingContent = leadingContent,
            supportingContent = supportingContent,
            content = mainContent,
        )
    } else {
        SegmentedListItem(
            shapes = shapes,
            modifier = modifier
                .componentEntrance()
                .fillMaxWidth(),
            enabled = enabled,
            colors = colors,
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = PaddingValues(all = MaterialTheme.spacing.large),
            leadingContent = leadingContent,
            supportingContent = supportingContent,
            content = mainContent,
        )
    }
}

/** [SettingsPreferenceItem] with an [ImageVector] icon. */
@Composable
fun SettingsPreferenceItem(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    useIconContainer: Boolean = false,
    iconColor: Color? = null,
    iconContainerColor: Color? = null,
    enabled: Boolean = true,
    shapes: ListItemShapes = PreferenceItemDefaults.segmentedShapes(index = 0, count = 1),
    colors: ListItemColors = PreferenceItemDefaults.colors(),
    onClick: (() -> Unit)? = {},
    ga4Event: Ga4EventData? = null,
    ga4EventProvider: (() -> Ga4EventData?)? = null,
) {
    SettingsPreferenceItem(
        modifier = modifier,
        icon = IconSource.Vector(imageVector = icon),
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
