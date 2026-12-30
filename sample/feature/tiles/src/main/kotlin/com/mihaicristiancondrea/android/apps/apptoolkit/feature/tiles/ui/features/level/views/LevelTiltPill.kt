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

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.level.models.LevelUnit
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.formatters.formatTilt
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/**
 * One direction's tilt. While it is [level], the pill turns to the accent, loses its corners and has a
 * check in place of its [icon].
 *
 * @param name The direction, for a screen reader.
 */
@Composable
internal fun LevelTiltPill(
    degrees: Float,
    level: Boolean,
    unit: LevelUnit,
    icon: ImageVector,
    name: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val container by animateColorAsState(
        targetValue = if (level) colors.primary else colors.primaryContainer,
        animationSpec = motion.defaultEffectsSpec(),
        label = "tilt-container",
    )
    val content by animateColorAsState(
        targetValue = if (level) colors.onPrimary else colors.onPrimaryContainer,
        animationSpec = motion.defaultEffectsSpec(),
        label = "tilt-content",
    )
    val corner by animateDpAsState(
        targetValue = if (level) 32.dp else 20.dp,
        animationSpec = motion.defaultSpatialSpec(),
        label = "tilt-corner",
    )
    val tilt = formatTilt(degrees = degrees, unit = unit, locale = LocalConfiguration.current.locales[0])
    val unitName = when (unit) {
        LevelUnit.Degrees, LevelUnit.Percent -> null
        LevelUnit.Metric -> stringResource(id = R.string.tool_level_unit_metric)
        LevelUnit.Imperial -> stringResource(id = R.string.tool_level_unit_imperial)
    }
    Surface(
        modifier = modifier
            .height(height = 64.dp)
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(size = corner.coerceAtLeast(minimumValue = 0.dp)),
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(
                space = MaterialTheme.spacing.small,
                alignment = Alignment.CenterHorizontally,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = if (level) ToolSymbols.Check else icon, contentDescription = name)
            Text(
                text = buildAnnotatedString {
                    append(tilt)
                    if (unitName != null) withStyle(SpanStyle(fontSize = 0.57.em, letterSpacing = 0.em)) { append(" $unitName") }
                },
                autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 28.sp),
                maxLines = 1,
                style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
            )
        }
    }
}
