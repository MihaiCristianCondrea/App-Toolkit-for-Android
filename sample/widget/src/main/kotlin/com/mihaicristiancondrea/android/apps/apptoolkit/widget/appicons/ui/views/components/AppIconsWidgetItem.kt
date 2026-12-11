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
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.constants.AppIconsWidgetDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.extensions.appWidgetClickAction
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetLayoutSpec
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.WidgetAppEntry

/**
 * One installed app's tile in the scrollable App Icons grid. A tap launches the app. The app's name
 * shows under its icon when the widget is wide enough to read it.
 */
@Composable
internal fun AppIconsWidgetItem(
    entry: WidgetAppEntry,
    layoutSpec: AppIconsWidgetLayoutSpec,
) {
    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(layoutSpec.cellHalfSpacing),
    ) {
        if (layoutSpec.showAppNames) {
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(GlanceTheme.colors.secondaryContainer)
                    .cornerRadius(layoutSpec.tileCornerRadius)
                    .padding(
                        horizontal = AppIconsWidgetDefaults.LABELED_TILE_HORIZONTAL_PADDING,
                        vertical = AppIconsWidgetDefaults.LABELED_TILE_VERTICAL_PADDING,
                    )
                    .appWidgetClickAction(entry.launchIntent)
                    .semantics { contentDescription = entry.app.name },
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                AppIcon(entry = entry, layoutSpec = layoutSpec)
                Spacer(modifier = GlanceModifier.height(AppIconsWidgetDefaults.LABEL_TOP_SPACING))
                Text(
                    text = entry.app.name,
                    maxLines = 1,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = AppIconsWidgetDefaults.LABEL_FONT_SIZE,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        } else {
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(layoutSpec.iconOnlyTileHeight)
                    .background(GlanceTheme.colors.secondaryContainer)
                    .cornerRadius(layoutSpec.tileCornerRadius)
                    .appWidgetClickAction(entry.launchIntent)
                    .semantics { contentDescription = entry.app.name },
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(entry = entry, layoutSpec = layoutSpec)
            }
        }
    }
}

@Composable
private fun AppIcon(
    entry: WidgetAppEntry,
    layoutSpec: AppIconsWidgetLayoutSpec,
) {
    Image(
        provider = ImageProvider(entry.icon),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = GlanceModifier
            .size(layoutSpec.iconSize)
            .cornerRadius(layoutSpec.iconCornerRadius),
    )
}
