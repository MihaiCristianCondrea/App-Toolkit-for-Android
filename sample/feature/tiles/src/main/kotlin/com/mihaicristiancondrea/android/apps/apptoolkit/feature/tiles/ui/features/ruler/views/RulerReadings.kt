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
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.RulerUnits
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.contracts.RulerToolEvent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.models.RulerMotion
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.ruler.states.RulerToolUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import kotlin.math.abs

/**
 * What the ruler measures: one reading for each scale, the simple ruler's hint, and whether the scales
 * move together.
 *
 * The first reading stays when only its unit changes and counts over to the other one.
 *
 * @param wide Puts the readings side by side, in the middle of the simple ruler.
 * @param numberHeight The simple ruler's text size, which follows the room between the scales instead of
 * the reader's font size: it is far larger than any text already.
 * @param lengthMillimetres How long the whole ruler is on this screen, before the calibration.
 */
@Composable
internal fun RulerReadings(
    state: RulerToolUiState,
    motion: RulerMotion,
    wide: Boolean,
    numberHeight: Dp,
    lengthMillimetres: Float,
    onEvent: (RulerToolEvent) -> Unit,
) {
    val both = state.shown.units == RulerUnits.Both
    val spatial = MaterialTheme.motionScheme
    val size = lerp(numberHeight, if (wide) 36.dp else 32.dp, motion.advanced)
    val metric = MaterialTheme.colorScheme.primary
    val imperial = if (state.settings.synced) metric else MaterialTheme.colorScheme.tertiary
    val first by animateColorAsState(if (state.shown.units == RulerUnits.Imperial) imperial else metric, spatial.defaultEffectsSpec(), label = "rulerFirst")
    val second by animateColorAsState(imperial, spatial.defaultEffectsSpec(), label = "rulerSecond")

    Column(horizontalAlignment = BiasAlignment.Horizontal(if (wide) -motion.advanced.coerceIn(0f, 1f) else -1f)) {
        if (wide) {
            Row {
                RulerReading(motion, motion.readingInches, lengthMillimetres, size, first)
                AnimatedVisibility(
                    visible = both,
                    enter = expandHorizontally(spatial.defaultSpatialSpec()) + fadeIn(spatial.defaultEffectsSpec()),
                    exit = shrinkHorizontally(spatial.defaultSpatialSpec()) + fadeOut(spatial.defaultEffectsSpec()),
                ) {
                    RulerReading(motion, 1f, lengthMillimetres, size, second, Modifier.padding(start = size * 0.75f))
                }
            }
        } else {
            RulerReading(motion, motion.readingInches, lengthMillimetres, size, first)
            AnimatedVisibility(
                visible = both,
                enter = expandVertically(spatial.defaultSpatialSpec()) + fadeIn(spatial.defaultEffectsSpec()),
                exit = shrinkVertically(spatial.defaultSpatialSpec()) + fadeOut(spatial.defaultEffectsSpec()),
            ) {
                RulerReading(motion, 1f, lengthMillimetres, size, second)
            }
        }
        AnimatedVisibility(
            visible = !state.settings.advanced,
            enter = expandVertically(spatial.defaultSpatialSpec()) + fadeIn(spatial.defaultEffectsSpec()),
            exit = shrinkVertically(spatial.defaultSpatialSpec()) + fadeOut(spatial.defaultEffectsSpec()),
        ) {
            Text(
                text = stringResource(R.string.tool_ruler_drag_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = MaterialTheme.spacing.small),
            )
        }
        AnimatedVisibility(
            visible = both,
            enter = expandVertically(spatial.defaultSpatialSpec()) + fadeIn(spatial.defaultEffectsSpec()),
            exit = shrinkVertically(spatial.defaultSpatialSpec()) + fadeOut(spatial.defaultEffectsSpec()),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = MaterialTheme.spacing.small)
                    .toggleable(value = state.settings.synced, role = Role.Checkbox) { onEvent(RulerToolEvent.SyncedChanged(it)) }
                    .heightIn(min = 48.dp),
            ) {
                Checkbox(checked = state.settings.synced, onCheckedChange = null)
                Text(
                    text = stringResource(R.string.tool_ruler_sync),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = MaterialTheme.spacing.medium),
                )
            }
        }
    }
}

/**
 * One measurement, [inches] of the way from centimetres to inches, with the unit's name half as tall.
 *
 * Only Latin digits stand closer together: Android leaves the spacing out for Arabic ones, which made
 * them wider than measured and wrapped the last one.
 */
@Composable
private fun RulerReading(
    motion: RulerMotion,
    inches: Float,
    lengthMillimetres: Float,
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val millimetres = lengthMillimetres / motion.scale
    val centimetres = motion.lines(RulerUnits.Metric).run { to - from } * millimetres / 10f
    val inched = motion.lines(RulerUnits.Imperial).run { to - from } * millimetres / 25.4f
    val value = stringResource(R.string.tool_ruler_value, lerp(centimetres, inched, inches))
    val unit = stringResource(if (inches > 0.5f) R.string.tool_ruler_unit_imperial else R.string.tool_ruler_unit_metric)
    val style = MaterialTheme.typography.displayLarge.copy(
        color = color,
        fontSize = with(LocalDensity.current) { size.toSp() },
        lineHeight = 1.15.em,
        letterSpacing = if (value.all { it.code < 128 }) (-0.04).em else 0.em,
        fontFeatureSettings = "tnum",
    )
    Row(modifier.semantics(mergeDescendants = true) {}) {
        Text(text = value, style = style, maxLines = 1, softWrap = false, modifier = Modifier.alignByBaseline())
        Text(
            text = unit,
            style = style.copy(fontSize = style.fontSize / 2, letterSpacing = 0.em),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .alignByBaseline()
                .padding(start = size / 8)
                .graphicsLayer { alpha = abs(1f - 2f * inches).coerceIn(0f, 1f) },
        )
    }
}
