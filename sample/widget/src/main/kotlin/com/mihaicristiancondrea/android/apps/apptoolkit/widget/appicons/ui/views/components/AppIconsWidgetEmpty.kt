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

package com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.views.components

import androidx.compose.runtime.Composable
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.components.CircleIconButton
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.actions.RefreshAppIconsWidgetAction
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.constants.AppIconsWidgetDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetLayoutSpec
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetStrings

/**
 * Empty state shown when none of the developer's apps is installed, or the catalog has none. Its
 * refresh button checks again after an app is installed.
 */
@Composable
internal fun AppIconsWidgetEmpty(
    layoutSpec: AppIconsWidgetLayoutSpec,
    strings: AppIconsWidgetStrings,
) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(bottom = layoutSpec.bottomPadding),
    ) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.secondaryContainer)
                .cornerRadius(AppIconsWidgetDefaults.GRID_CONTAINER_CORNER_RADIUS)
                .padding(AppIconsWidgetDefaults.STATE_CARD_PADDING),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                if (layoutSpec.showStateIcon) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_more_apps),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onSecondaryContainer),
                        modifier = GlanceModifier.size(AppIconsWidgetDefaults.STATE_ICON_SIZE),
                    )
                    Spacer(modifier = GlanceModifier.height(AppIconsWidgetDefaults.STATE_ITEM_SPACING))
                }
                Text(
                    text = strings.emptyMessage,
                    maxLines = 2,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = AppIconsWidgetDefaults.STATE_MESSAGE_FONT_SIZE,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    ),
                )
                if (layoutSpec.showStateMessage) {
                    Spacer(modifier = GlanceModifier.height(AppIconsWidgetDefaults.STATE_ITEM_SPACING))
                    CircleIconButton(
                        imageProvider = ImageProvider(R.drawable.ic_widget_refresh),
                        contentDescription = strings.refreshLabel,
                        onClick = actionRunCallback<RefreshAppIconsWidgetAction>(),
                        backgroundColor = GlanceTheme.colors.primary,
                        contentColor = GlanceTheme.colors.onPrimary,
                    )
                }
            }
        }
    }
}
