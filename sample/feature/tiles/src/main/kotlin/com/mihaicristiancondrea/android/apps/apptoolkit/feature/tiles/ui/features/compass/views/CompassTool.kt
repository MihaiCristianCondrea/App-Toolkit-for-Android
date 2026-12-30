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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.constants.CompassDialConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.compassDirection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.toolAccentOf
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.Cookie8Shape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import kotlin.math.roundToInt

/**
 * Compass: a rose of ticks every 5°, degree numbers every 30° and the four cardinal names that turns against the
 * heading, so the fixed pointer in the middle always points where the phone points. Matches `compassRose()` in
 * `marketing/ui/src/kit/tool-bodies.js`; the rose is laid out on a 200-unit square, as the web one is.
 */
@Composable
fun CompassTool(azimuth: Float, compact: Boolean = false) {
    val heading = azimuth.roundToInt().mod(CompassDialConstants.FULL_TURN)
    val direction = compassDirection(azimuth)
    val colors = ToolCardDefaults.colors(accent = toolAccentOf(toolId = ToolkitTileIds.COMPASS))

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompassRose(azimuth, Modifier.size(if (compact) 112.dp else 272.dp).clip(Cookie8Shape))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.tile_service_azimuth_format, heading),
                style = (if (compact) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.displayMedium).copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = direction,
                style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.headlineSmall,
                color = colors.accent,
            )
            if (!compact) Text(
                text = stringResource(R.string.tool_compass_magnetic_north),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
