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

import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.domain.models.LevelReading
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.constants.LevelDrawingConstants
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.effects.rememberLevelMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.extensions.drawLevelTube
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.extensions.drawLevelVial
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.styles.LevelColors
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.Cookie16Shape

/**
 * A tube for each direction and a vial for both, in one square. What is level turns to the accent, and a
 * tube loses its corners too. [modifier] gives it a square size.
 */
@Composable
internal fun LevelGlasses(reading: LevelReading, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val motion = rememberLevelMotion(reading = reading)
    val colors = remember(scheme) {
        LevelColors(
            container = scheme.primaryContainer,
            onContainer = scheme.onPrimaryContainer,
            accent = scheme.primary,
            onAccent = scheme.onPrimary,
        )
    }
    val description = stringResource(id = if (reading.level) R.string.tile_preview_level_result else R.string.widget_level_tilted)
    Spacer(
        modifier = modifier
            .semantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            }
            .drawWithCache {
                val side = LevelDrawingConstants.SIDE
                val tube = LevelDrawingConstants.TUBE
                val radius = LevelDrawingConstants.VIAL_RADIUS
                val face = Path().apply {
                    addOutline(Cookie16Shape.createOutline(Size(radius * 2f, radius * 2f), layoutDirection, this@drawWithCache))
                    translate(Offset(-radius, -radius))
                }
                val check = PathParser().parsePathString("M-3 4.2-7.2 0l-1.4 1.4L-3 7 9-5 7.6-6.4z").toPath()
                onDrawBehind {
                    scale(size.width / side, Offset.Zero) {
                        translate(side / 2f, tube / 2f) {
                            drawLevelTube(side, motion.side, motion.sideRound, motion.sideLevel, colors)
                        }
                        withTransform({
                            translate(side - tube / 2f, side - radius)
                            rotate(90f, Offset.Zero)
                        }) {
                            drawLevelTube(radius * 2f, motion.front, motion.frontRound, motion.frontLevel, colors)
                        }
                        translate(radius, side - radius) {
                            drawLevelVial(face, check, motion, colors)
                        }
                    }
                }
            },
    )
}
