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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.states.LiveToolsUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.backgroundShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import kotlin.math.roundToInt

/**
 * Quick Tools overview widget for the Flashlight tool. Fills its burst face proportionally to the
 * current torch level and supports vertical drag gestures on devices with torch dimming.
 */
@Composable
internal fun FlashlightWidget(
    tile: ToolkitTile,
    live: () -> LiveToolsUiState,
    onLevel: (Int) -> Unit,
    modifier: Modifier,
    shape: Shape,
    onOpen: () -> Unit,
) {
    val torch = live().torch
    val maximum = torch.capabilities.maximumLevel
    val dims = torch.capabilities.supportsDimming && maximum > 1
    val level = if (torch.isEnabled) {
        torch.currentLevel.coerceIn(minimumValue = 0, maximumValue = maximum.coerceAtLeast(1))
    } else {
        0
    }
    val fraction = when {
        !torch.isEnabled -> 0f
        dims -> level.toFloat() / maximum
        else -> 1f
    }
    val colors = ToolCardDefaults.colors(accent = tile.accent)
    val latestLevel by rememberUpdatedState(newValue = onLevel)
    val haptic = LocalHapticFeedback.current
    val swipe = if (dims) {
        Modifier.pointerInput(key1 = maximum) {
            detectVerticalDragGestures(
                onDragStart = {
                    haptic.performHapticFeedback(hapticFeedbackType = HapticFeedbackType.TextHandleMove)
                },
            ) { change, _ ->
                change.consume()
                val requested = ((1f - change.position.y / size.height) * maximum)
                    .roundToInt()
                    .coerceIn(minimumValue = 0, maximumValue = maximum)
                latestLevel(requested)
            }
        }
    } else {
        Modifier
    }

    LiveWidget(
        label = stringResource(id = R.string.widget_flashlight),
        colors = colors,
        faceShape = tile.icon.backgroundShape(),
        value = when {
            !torch.isEnabled -> stringResource(id = R.string.flash_dimmer_off)
            dims -> stringResource(id = R.string.widget_flash_level, level, maximum)
            else -> stringResource(id = R.string.flash_dimmer_on)
        },
        note = stringResource(
            id = if (dims) R.string.widget_flash_swipe else R.string.widget_flash_tap,
        ),
        onClick = onOpen,
        modifier = modifier,
        shape = shape,
        signal = true,
        faceModifier = swipe,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(fraction = fraction)
                .align(alignment = Alignment.BottomCenter)
                .background(color = colors.accentContainer),
        )
        Icon(
            imageVector = if (torch.isEnabled) ToolSymbols.FlashlightOn else ToolSymbols.FlashlightOff,
            contentDescription = null,
            modifier = Modifier.size(size = MaterialTheme.size.extraExtraLarge),
            tint = colors.onContainer,
        )
    }
}
