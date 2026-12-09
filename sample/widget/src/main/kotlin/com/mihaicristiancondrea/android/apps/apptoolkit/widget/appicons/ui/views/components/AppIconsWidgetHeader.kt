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
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.components.CircleIconButton
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MoreAppsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.R
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.actions.RefreshAppIconsWidgetAction
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.constants.AppIconsWidgetDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetLayoutSpec
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetStrings

/**
 * Compact widget header with an action that opens the More Apps bottom sheet in App Toolkit
 * and a refresh button that reloads the catalog on demand.
 */
@Composable
internal fun AppIconsWidgetHeader(
    layoutSpec: AppIconsWidgetLayoutSpec,
    strings: AppIconsWidgetStrings,
) {
    val moreAppsIntent = MoreAppsLink.intentFor(LocalContext.current.packageName)

    if (layoutSpec.showHeaderTitle) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(horizontal = layoutSpec.horizontalPadding, vertical = 2.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier
                    .defaultWeight()
                    .height(AppIconsWidgetDefaults.HEADER_HEIGHT)
                    .cornerRadius(AppIconsWidgetDefaults.HEADER_ACTION_CORNER_RADIUS)
                    .padding(horizontal = 4.dp)
                    .clickable(actionStartActivity(moreAppsIntent))
                    .semantics { contentDescription = strings.openMoreAppsDescription },
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_more_apps),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(GlanceTheme.colors.onSurface),
                    modifier = GlanceModifier.size(AppIconsWidgetDefaults.HEADER_ICON_SIZE),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = strings.headerTitle,
                    maxLines = 1,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = AppIconsWidgetDefaults.HEADER_TITLE_FONT_SIZE,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
            CircleIconButton(
                imageProvider = ImageProvider(R.drawable.ic_widget_refresh),
                contentDescription = strings.refreshLabel,
                onClick = actionRunCallback<RefreshAppIconsWidgetAction>(),
                backgroundColor = null,
                contentColor = GlanceTheme.colors.onSurfaceVariant,
            )
        }
    } else {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            CircleIconButton(
                imageProvider = ImageProvider(R.drawable.ic_widget_more_apps),
                contentDescription = strings.openMoreAppsDescription,
                onClick = actionStartActivity(moreAppsIntent),
                backgroundColor = null,
                contentColor = GlanceTheme.colors.onSurface,
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            CircleIconButton(
                imageProvider = ImageProvider(R.drawable.ic_widget_refresh),
                contentDescription = strings.refreshLabel,
                onClick = actionRunCallback<RefreshAppIconsWidgetAction>(),
                backgroundColor = null,
                contentColor = GlanceTheme.colors.onSurfaceVariant,
            )
        }
    }
}
