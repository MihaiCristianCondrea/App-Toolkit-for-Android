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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.contracts.LevelToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.states.LevelToolUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/**
 * The Bubble Level. Its glasses take the height the window leaves them, and stand beside the readings
 * where the window is wide. The screen stays on, as nobody touches a phone that lies on a shelf.
 */
@Composable
internal fun LevelTool(state: LevelToolUiState, onEvent: (LevelToolEvent) -> Unit) {
    val window = LocalWindowInfo.current.containerDpSize
    if (window.width >= 600.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .keepScreenOn(),
            horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraLargeIncreased),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LevelGlasses(
                reading = state.reading,
                modifier = Modifier
                    .width(width = (window.height - 236.dp).coerceIn(minimumValue = 200.dp, maximumValue = 320.dp))
                    .aspectRatio(ratio = 1f),
            )
            LevelPanel(state = state, onEvent = onEvent, modifier = Modifier.weight(weight = 1f))
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .keepScreenOn(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.large),
        ) {
            LevelGlasses(
                reading = state.reading,
                modifier = Modifier
                    .widthIn(max = (window.height - 366.dp).coerceIn(minimumValue = 200.dp, maximumValue = 400.dp))
                    .fillMaxWidth()
                    .aspectRatio(ratio = 1f),
            )
            LevelPanel(state = state, onEvent = onEvent)
        }
    }
}
