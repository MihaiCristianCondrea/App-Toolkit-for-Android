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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.StatusColors
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetLabel
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetNote
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.WidgetValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.MediumVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.SmallVerticalSpacer

/**
 * Quick Tools live overview widget matching `.qt-live` in `marketing/ui/src/kit/kit.css`: an
 * uppercase [label], the tool's [face] clipped to [faceShape] over an sRGB accent-tinted surface,
 * a bold [value], and a supporting [note].
 *
 * @param signal Tints the card container with [accent] and left-aligns the value and note, as used
 * by Flashlight and SOS.
 */
@Composable
internal fun LiveWidget(
    label: String,
    accent: StatusColors,
    faceShape: Shape,
    value: String,
    note: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    signal: Boolean = false,
    faceModifier: Modifier = Modifier,
    face: @Composable BoxScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val container = if (signal) {
        accent.container.copy(alpha = 0.16f).compositeOver(background = scheme.surfaceContainerHigh)
    } else {
        scheme.surfaceContainerHigh
    }
    val faceColor = accent.container
        .copy(alpha = if (signal) 0.30f else 0.22f)
        .compositeOver(background = scheme.surfaceContainerLowest)
    val faceSize: Dp = if (signal) 156.dp else 148.dp

    Surface(
        onClick = onClick,
        modifier = modifier.animateVisibility(),
        shape = shape,
        color = container,
        contentColor = scheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(
                start = if (signal) MaterialTheme.spacing.large else MaterialTheme.spacing.medium,
                end = if (signal) MaterialTheme.spacing.large else MaterialTheme.spacing.medium,
                top = MaterialTheme.spacing.large,
                bottom = MaterialTheme.spacing.largeIncreased,
            ),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WidgetLabel(
                text = label,
                modifier = Modifier.align(alignment = Alignment.Start),
                color = if (signal) accent.content else scheme.onSurfaceVariant,
            )
            SmallVerticalSpacer()
            Box(
                modifier = faceModifier
                    .size(size = faceSize)
                    .clip(shape = faceShape)
                    .background(color = faceColor),
                contentAlignment = Alignment.Center,
                content = face,
            )
            if (signal) MediumVerticalSpacer() else SmallVerticalSpacer()
            WidgetValue(
                text = value,
                size = if (signal) 24 else 28,
                modifier = if (signal) Modifier.align(alignment = Alignment.Start) else Modifier,
            )
            WidgetNote(
                text = note,
                color = accent.content,
                modifier = if (signal) Modifier.align(alignment = Alignment.Start) else Modifier,
            )
        }
    }
}
