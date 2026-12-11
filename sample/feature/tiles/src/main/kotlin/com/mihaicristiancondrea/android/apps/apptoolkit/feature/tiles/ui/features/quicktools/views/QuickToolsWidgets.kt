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

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.LocalToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.ToolExposure
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics.trackToolExposure

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.accent
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileIds
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.compass.views.CompassRose
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.views.LevelFace
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.quicktools.states.LiveToolsUiState
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.compassDirection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.mappers.backgroundShape
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolkitTile
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog.ToolPair
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.collections.immutable.ImmutableList

/**
 * Renders the overview widgets for a single Quick Tools category, switching between full-width
 * cards for single-tool categories and paired live widgets for two-tool categories.
 */
@Composable
internal fun QuickToolsWidgets(
    tools: ImmutableList<ToolkitTile>,
    live: () -> LiveToolsUiState,
    onOpen: (ToolkitTile) -> Unit,
    onLevel: (Int) -> Unit,
) {
    val single = tools.singleOrNull()
    val exposure: ToolExposure? = LocalToolExposure.current
    when (single?.id) {
        ToolkitTileIds.BREATHING -> return BreatheCard(
            tile = single,
            onOpen = { onOpen(single) },
            modifier = Modifier.trackToolExposure(exposure = exposure, toolId = single.id),
        )

        ToolkitTileIds.MATERIAL_COLORS -> return MaterialColorsCard(
            tile = single,
            onOpen = { onOpen(single) },
            modifier = Modifier.trackToolExposure(exposure = exposure, toolId = single.id),
        )

        ToolkitTileIds.WATER_EJECT -> return WaterEjectWidget(
            tile = single,
            modifier = Modifier
                .fillMaxWidth()
                .trackToolExposure(exposure = exposure, toolId = single.id),
            onOpen = { onOpen(single) },
        )
    }

    ToolPair(tools = tools) { tile, shape ->
        val modifier = Modifier
            .weight(weight = 1f)
            .fillMaxHeight()
            .trackToolExposure(exposure = exposure, toolId = tile.id)
        when (tile.id) {
            ToolkitTileIds.COMPASS -> {
                val currentLive = live()
                val heading = currentLive.heading.roundToInt().mod(360)
                LiveWidget(
                    label = stringResource(id = tile.titleResId),
                    colors = ToolCardDefaults.colors(accent = tile.accent),
                    faceShape = tile.icon.backgroundShape(),
                    value = stringResource(id = R.string.tile_service_azimuth_format, heading),
                    note = compassDirection(azimuth = currentLive.heading),
                    onClick = { onOpen(tile) },
                    modifier = modifier,
                    shape = shape,
                ) {
                    CompassRose(
                        azimuth = live().heading,
                        modifier = Modifier.size(size = 136.dp),
                        face = false,
                        degreeLabels = false,
                    )
                }
            }

            ToolkitTileIds.BUBBLE_LEVEL -> {
                val currentLive = live()
                val flat = abs(currentLive.pitch) < 1f && abs(currentLive.roll) < 1f
                LiveWidget(
                    label = stringResource(id = tile.titleResId),
                    colors = ToolCardDefaults.colors(accent = tile.accent),
                    faceShape = tile.icon.backgroundShape(),
                    value = stringResource(
                        id = if (flat) R.string.tile_preview_level_result else R.string.widget_level_tilted,
                    ),
                    note = String.format(
                        LocalConfiguration.current.locales[0],
                        "%.1f° · %.1f°",
                        abs(currentLive.roll),
                        abs(currentLive.pitch),
                    ),
                    onClick = { onOpen(tile) },
                    modifier = modifier,
                    shape = shape,
                ) {
                    val faceLive = live()
                    LevelFace(
                        pitch = faceLive.pitch,
                        roll = faceLive.roll,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            ToolkitTileIds.FLASH_DIMMER -> FlashlightWidget(
                tile = tile,
                live = live,
                onLevel = onLevel,
                modifier = modifier,
                shape = shape,
                onOpen = { onOpen(tile) },
            )

            else -> {
                val colors = ToolCardDefaults.colors(accent = tile.accent)
                LiveWidget(
                    label = stringResource(id = R.string.tile_sos_title),
                    colors = colors,
                    faceShape = tile.icon.backgroundShape(),
                    value = stringResource(id = R.string.morse_ready),
                    note = stringResource(id = R.string.widget_sos_note),
                    onClick = { onOpen(tile) },
                    modifier = modifier,
                    shape = shape,
                    signal = true,
                ) {
                    Text(
                        text = "SOS",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 30.sp,
                            lineHeight = 30.sp,
                            letterSpacing = 1.sp,
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.accent,
                    )
                }
            }
        }
    }
}
