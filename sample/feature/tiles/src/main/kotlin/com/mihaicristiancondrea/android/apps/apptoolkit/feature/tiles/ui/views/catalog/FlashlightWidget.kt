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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.backgroundShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.iconColors
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.imageVector
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.states.LiveToolsUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import kotlin.math.roundToInt

/** The torch: the burst fills like a progress bar with the brightness, and a vertical swipe over it sets it. */
@Composable
internal fun FlashlightWidget(
    tile: ToolkitTile,
    live: () -> LiveToolsUiState,
    onLevel: (Int) -> Unit,
    modifier: Modifier,
    shape: androidx.compose.ui.graphics.Shape,
    onOpen: () -> Unit,
) {
    val torch = live().torch
    val maximum = torch.capabilities.maximumLevel
    val dims = torch.capabilities.supportsDimming && maximum > 1
    val level = if (torch.isEnabled) torch.currentLevel.coerceIn(0, maximum.coerceAtLeast(1)) else 0
    val fraction = if (!torch.isEnabled) 0f else if (dims) level.toFloat() / maximum else 1f
    val accent = tile.icon.iconColors()
    val latestLevel by rememberUpdatedState(onLevel)
    val haptic = LocalHapticFeedback.current
    val swipe = if (dims) Modifier.pointerInput(maximum) {
        detectVerticalDragGestures(onDragStart = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }) { change, _ ->
            change.consume()
            latestLevel(((1f - change.position.y / size.height) * maximum).roundToInt().coerceIn(0, maximum))
        }
    } else Modifier
    LiveWidget(
        label = stringResource(R.string.widget_flashlight),
        accent = accent,
        faceShape = tile.icon.backgroundShape(),
        value = when {
            !torch.isEnabled -> stringResource(R.string.flash_dimmer_off)
            dims -> stringResource(R.string.widget_flash_level, level, maximum)
            else -> stringResource(R.string.flash_dimmer_on)
        },
        note = stringResource(if (dims) R.string.widget_flash_swipe else R.string.widget_flash_tap),
        onClick = onOpen,
        modifier = modifier,
        shape = shape,
        signal = true,
        faceModifier = swipe,
    ) {
        Box(Modifier.fillMaxWidth().fillMaxHeight(fraction).align(Alignment.BottomCenter).background(accent.container))
        Icon(
            imageVector = if (torch.isEnabled) ToolSymbols.FlashlightOn else ToolSymbols.FlashlightOff,
            contentDescription = null,
            modifier = Modifier.size(size = MaterialTheme.size.extraExtraLarge),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}
