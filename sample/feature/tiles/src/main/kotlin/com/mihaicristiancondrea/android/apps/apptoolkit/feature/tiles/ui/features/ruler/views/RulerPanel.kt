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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolChoice
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolSheetHeader
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import kotlinx.collections.immutable.persistentListOf

/**
 * Everything between the scales: the tool's header, the Simple / Advanced switch, the readings and, in
 * the advanced ruler, the settings.
 *
 * @param width The room between both scales, which decides the layout and how wide a text gets. It stays
 * the same when a scale folds away, so the layout does too and no text wraps differently.
 */
@Composable
internal fun RulerPanel(
    tile: ToolkitTile,
    state: RulerToolUiState,
    motion: RulerMotion,
    landscape: Boolean,
    width: Dp,
    lengthMillimetres: Float,
    onEvent: (RulerToolEvent) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wide = width >= 600.dp
    val scheme = MaterialTheme.motionScheme
    val side = with(LocalDensity.current) { 24.dp.roundToPx() }
    val padding = if (wide) MaterialTheme.spacing.extraLargeCompact else MaterialTheme.spacing.medium
    val textWidth = if (wide) null else width - padding * 2
    RulerPanelLayout(
        wide = wide,
        advanced = { motion.advanced },
        header = { ToolSheetHeader(tile = tile, onClose = onClose, stackedWidth = textWidth) },
        mode = {
            ToolChoice(
                options = persistentListOf(stringResource(R.string.tool_ruler_simple), stringResource(R.string.tool_ruler_advanced)),
                selected = if (state.settings.advanced) 1 else 0,
                onSelect = { onEvent(RulerToolEvent.AdvancedChanged(it == 1)) },
                primary = true,
            )
        },
        readings = {
            RulerReadings(
                state = state,
                motion = motion,
                wide = wide,
                numberHeight = if (wide) 72.dp else (width * 0.24f).coerceIn(40.dp, 57.dp),
                lengthMillimetres = lengthMillimetres,
                onEvent = onEvent,
            )
        },
        settings = {
            AnimatedVisibility(
                visible = state.settings.advanced,
                enter = fadeIn(scheme.defaultEffectsSpec()) + if (wide) {
                    slideInHorizontally(scheme.defaultSpatialSpec()) { side }
                } else {
                    expandVertically(scheme.defaultSpatialSpec(), expandFrom = Alignment.Top)
                },
                exit = fadeOut(scheme.defaultEffectsSpec()) + if (wide) {
                    slideOutHorizontally(scheme.defaultSpatialSpec()) { side }
                } else {
                    shrinkVertically(scheme.defaultSpatialSpec(), shrinkTowards = Alignment.Top)
                },
            ) {
                RulerSettingsPanel(
                    state = state,
                    landscape = landscape,
                    columns = if (width >= 940.dp) 2 else 1,
                    textWidth = textWidth ?: Dp.Unspecified,
                    onEvent = onEvent,
                    modifier = if (wide) Modifier.offset(y = -MaterialTheme.spacing.largeIncreased) else Modifier,
                )
            }
        },
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = padding, top = MaterialTheme.spacing.large, end = padding, bottom = MaterialTheme.spacing.extraLargeCompact),
    )
}
