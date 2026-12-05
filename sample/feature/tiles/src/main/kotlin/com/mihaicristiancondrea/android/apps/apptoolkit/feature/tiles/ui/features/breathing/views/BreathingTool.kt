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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.breathing.views

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.BreathingPhase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.BreathingState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.ResultPill
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

@Composable
fun BreathingTool(state: BreathingState) {
    val scaleState = animateFloatAsState(
        targetValue = state.progress,
        animationSpec = spring(),
        label = "breathing-scale"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {

        Box(
            modifier = Modifier
                .size(200.dp)
                .graphicsLayer {
                    val scale = scaleState.value
                    scaleX = scale
                    scaleY = scale
                }
                .background(
                    when (state.phase) {
                        BreathingPhase.INHALE -> MaterialTheme.colorScheme.primaryContainer
                        BreathingPhase.EXHALE -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ToolSymbols.Favorite,
                contentDescription = null,
                modifier = Modifier.size(size = MaterialTheme.size.huge),
                tint = when (state.phase) {
                    BreathingPhase.INHALE -> MaterialTheme.colorScheme.primary
                    BreathingPhase.EXHALE -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ResultPill(label = stringResource(when (state.phase) {
                BreathingPhase.INHALE -> R.string.breathe_inhale
                BreathingPhase.EXHALE -> R.string.breathe_exhale
                BreathingPhase.HOLD_FULL, BreathingPhase.HOLD_EMPTY -> R.string.breathe_hold
                else -> R.string.morse_ready
            }))
            ResultPill(label = "${state.secondsLeft}s", start = false)
        }
    }
}
