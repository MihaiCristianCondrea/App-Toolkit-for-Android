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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.BreathingPhaseConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.backgroundShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.imageVector
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.animateVisibility

/**
 * Full-width Quick Tools card for the Breathing tool, showing its icon badge, title, and box
 * breathing phase timings on the tool's warm tonal card.
 */
@Composable
internal fun BreatheCard(
    tile: ToolkitTile,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ToolCardDefaults.colors(accent = tile.accent)
    val steps = listOf(
        R.string.breathe_inhale to BreathingPhaseConstants.DURATION_INHALE,
        R.string.breathe_hold to BreathingPhaseConstants.DURATION_HOLD_FULL,
        R.string.breathe_exhale to BreathingPhaseConstants.DURATION_EXHALE,
        R.string.breathe_hold to BreathingPhaseConstants.DURATION_HOLD_EMPTY,
    )
    Surface(
        onClick = onOpen,
        modifier = modifier
            .fillMaxWidth()
            .animateVisibility(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.container,
        contentColor = colors.onContainer,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.largeIncreased,
                vertical = MaterialTheme.spacing.large,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.large),
        ) {
            Box(
                modifier = Modifier
                    .size(size = 72.dp)
                    .clip(shape = tile.icon.backgroundShape())
                    .background(color = colors.visualContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = tile.icon.imageVector(),
                    contentDescription = null,
                    modifier = Modifier.size(size = MaterialTheme.size.large),
                    tint = colors.accent,
                )
            }
            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
            ) {
                Text(
                    text = stringResource(id = tile.titleResId),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.medium),
                    verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
                ) {
                    steps.forEach { (nameResId, millis) ->
                        Text(
                            text = stringResource(
                                id = R.string.widget_breathe_step,
                                stringResource(id = nameResId),
                                (millis / 1000L).toInt(),
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = colors.accent,
                        )
                    }
                }
            }
        }
    }
}
