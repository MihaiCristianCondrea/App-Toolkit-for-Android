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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import kotlinx.collections.immutable.persistentListOf

/**
 * The ruler's controls, the same in both modes: the title, the Simple / Advanced switch and the
 * reading stay where they are, and the advanced settings unfold under them. In simple mode the
 * panel is see-through, so a drag anywhere outside the reading moves the reading line.
 */
@Composable
internal fun RulerPanel(
    state: RulerToolUiState,
    millimetres: Float,
    landscape: Boolean,
    onEvent: (RulerToolEvent) -> Unit,
    onClose: () -> Unit,
) {
    val settings = state.settings
    val background by animateColorAsState(
        targetValue = if (settings.advanced) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        label = "rulerPanel",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState(), enabled = settings.advanced)
            .padding(MaterialTheme.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.tile_ruler_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
            )
            GeneralButton(
                style = GeneralButtonStyle.Text,
                onClick = onClose,
                icon = IconSource.Vector(ToolSymbols.Close),
                contentDescription = stringResource(R.string.tool_dialog_close_content_description),
            )
        }
        RulerChoice(
            options = persistentListOf(stringResource(R.string.tool_ruler_simple), stringResource(R.string.tool_ruler_advanced)),
            selected = if (settings.advanced) 1 else 0,
            onSelect = { onEvent(RulerToolEvent.AdvancedChanged(it == 1)) },
        )
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = MaterialTheme.spacing.extraLargeCompact, vertical = MaterialTheme.spacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                RulerReading(settings.units, millimetres)
                AnimatedVisibility(visible = !settings.advanced) {
                    Text(
                        text = stringResource(R.string.tool_ruler_drag_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.extraSmall).widthIn(max = 200.dp),
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = settings.advanced,
            enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
        ) {
            RulerSettingsPanel(state, landscape, onEvent)
        }
    }
}

/** The reading in the units the ruler shows; with both scales, millimetres first and inches under them. */
@Composable
private fun RulerReading(units: RulerUnits, millimetres: Float) {
    val metric = stringResource(R.string.tool_ruler_mm_value, millimetres)
    val imperial = stringResource(R.string.tool_ruler_inches_value, millimetres / 25.4f)
    Text(
        text = if (units == RulerUnits.Imperial) imperial else metric,
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.primary,
    )
    if (units == RulerUnits.Both) {
        Text(text = imperial, style = MaterialTheme.typography.titleLarge)
    }
}
