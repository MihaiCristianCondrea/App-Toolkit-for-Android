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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolCardColors
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.measure.styles.MeasureWidgetDetailStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/**
 * Reading block rendered beneath a Measure preview face: the [value] in the card's accent followed by
 * a supporting [note].
 */
@Composable
internal fun MeasureDetail(
    value: String,
    note: String,
    colors: ToolCardColors,
) {
    Column(verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall)) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(lineHeight = 34.sp),
            fontWeight = FontWeight.Medium,
            color = colors.accent,
            maxLines = 1,
        )
        Text(
            text = note,
            style = MeasureWidgetDetailStyle,
            color = colors.supporting,
        )
    }
}
