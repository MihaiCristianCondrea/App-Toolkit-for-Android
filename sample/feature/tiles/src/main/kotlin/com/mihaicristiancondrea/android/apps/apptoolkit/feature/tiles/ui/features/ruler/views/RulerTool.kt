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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.views

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.effects.rememberRulerMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.extensions.betweenScales
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile

/**
 * A ruler at the screen's real scale, drawn flush with the screen's edges so an object can be laid
 * against the bezel.
 *
 * It follows the display: the scales run down the long side in portrait and along it in landscape, and
 * their spacing comes from the display's physical pixel density on that axis.
 *
 * The simple ruler always shows the real centimetres and inches, one along each edge. The advanced ruler
 * adds a measurement range between two lines and the settings that change the scales, and only it follows
 * them, the calibration included. Each scale has lines of its own, or both move together.
 *
 * A scale folds into its edge only when its side is left empty. A change on its own side leaves it open:
 * it stretches from centimetres to inches, and slides along when its zero goes to the other end.
 */
@Composable
fun RulerTool(
    tile: ToolkitTile,
    state: RulerToolUiState,
    onEvent: (RulerToolEvent) -> Unit,
    onClose: () -> Unit = {},
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        FullScreenRulerWindow()
        val density = LocalDensity.current
        val metrics = LocalView.current.resources.displayMetrics
        val motion = rememberRulerMotion(state)
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            BoxWithConstraints {
                val landscape = maxWidth > maxHeight
                val reported = if (landscape) metrics.xdpi else metrics.ydpi
                val pixelsPerMillimetre = (reported.takeIf { it.isFinite() && it > 0f } ?: (density.density * 160f)) / 25.4f
                val length = with(density) { (if (landscape) maxWidth else maxHeight).toPx() }
                RulerScales(
                    state = state,
                    motion = motion,
                    landscape = landscape,
                    pixelsPerMillimetre = pixelsPerMillimetre,
                    onEvent = onEvent,
                    modifier = Modifier.fillMaxSize(),
                )
                RulerPanel(
                    tile = tile,
                    state = state,
                    motion = motion,
                    landscape = landscape,
                    width = if (landscape) maxWidth else maxWidth - 176.dp,
                    lengthMillimetres = length / pixelsPerMillimetre,
                    onEvent = onEvent,
                    onClose = onClose,
                    modifier = Modifier
                        .fillMaxSize()
                        .betweenScales(motion, landscape)
                        .safeDrawingPadding(),
                )
            }
        }
    }
}
