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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.contracts.LevelToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelUnit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.states.LevelToolUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ToolChoice
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import kotlinx.collections.immutable.persistentListOf

/** The tilt in both directions, and the unit it reads in. */
@Composable
internal fun LevelPanel(state: LevelToolUiState, onEvent: (LevelToolEvent) -> Unit, modifier: Modifier = Modifier) {
    val reading = state.reading
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.large)) {
        Row(horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall)) {
            LevelTiltPill(
                degrees = reading.side,
                level = reading.sideLevel,
                unit = state.unit,
                icon = ToolSymbols.SwapHoriz,
                name = stringResource(id = R.string.tool_level_side),
                modifier = Modifier.weight(weight = 1f),
            )
            LevelTiltPill(
                degrees = reading.front,
                level = reading.frontLevel,
                unit = state.unit,
                icon = ToolSymbols.SwapVert,
                name = stringResource(id = R.string.tool_level_front),
                modifier = Modifier.weight(weight = 1f),
            )
        }
        ToolChoice(
            options = persistentListOf(
                stringResource(id = R.string.tool_level_unit_degrees),
                stringResource(id = R.string.tool_level_unit_percent),
                stringResource(id = R.string.tool_level_unit_metric),
                stringResource(id = R.string.tool_level_unit_imperial),
            ),
            selected = state.unit.ordinal,
            onSelect = { index -> onEvent(LevelToolEvent.UnitSelected(unit = LevelUnit.entries[index])) },
            primary = true,
        )
    }
}
