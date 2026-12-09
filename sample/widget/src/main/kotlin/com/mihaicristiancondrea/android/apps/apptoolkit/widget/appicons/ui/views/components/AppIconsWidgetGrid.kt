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
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.GridCells
import androidx.glance.appwidget.lazy.LazyVerticalGrid
import androidx.glance.appwidget.lazy.items
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.constants.AppIconsWidgetDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetLayoutSpec
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.AppIconsWidgetStrings
import com.mihaicristiancondrea.android.apps.apptoolkit.widget.appicons.ui.models.WidgetAppEntry
import kotlinx.collections.immutable.ImmutableList

/**
 * Vertically scrollable adaptive grid clipped to the inner rounded container corners.
 */
@Composable
internal fun AppIconsWidgetGrid(
    apps: ImmutableList<WidgetAppEntry>,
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
                .cornerRadius(AppIconsWidgetDefaults.GRID_CONTAINER_CORNER_RADIUS),
        ) {
            LazyVerticalGrid(
                gridCells = GridCells.Fixed(count = layoutSpec.columns),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = GlanceModifier.fillMaxSize(),
            ) {
                items(
                    items = apps,
                    itemId = { entry -> entry.app.packageName.stablePositiveItemId() },
                ) { entry ->
                    AppIconsWidgetItem(
                        entry = entry,
                        layoutSpec = layoutSpec,
                        strings = strings,
                    )
                }
            }
        }
    }
}

/**
 * Computes a deterministic non-negative 63-bit FNV-1a identifier for a package name so
 * `LazyVerticalGrid` item IDs remain stable across refreshes and never collide with Glance's
 * negative reserved range.
 */
internal fun String.stablePositiveItemId(): Long {
    var hash = -0x340d631b7bdddcdbL
    for (ch in this) {
        hash = hash xor ch.code.toLong()
        hash *= 0x100000001b3L
    }
    return (hash and Long.MAX_VALUE).coerceAtLeast(1L)
}
