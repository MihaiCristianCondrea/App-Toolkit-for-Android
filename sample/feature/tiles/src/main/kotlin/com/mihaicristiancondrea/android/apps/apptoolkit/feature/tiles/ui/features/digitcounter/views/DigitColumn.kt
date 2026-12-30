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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.digitcounter.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.formatters.formatNumber

/** One [digit]'s bar with its [count] above it. Digits that are not in the text step back. */
@Composable
internal fun DigitColumn(digit: Int, count: Int, share: Float, modifier: Modifier = Modifier) {
    val content = LocalContentColor.current
    val text = if (count > 0) content else content.copy(alpha = 0.6f)
    val digitText = formatNumber(digit)
    val countText = formatNumber(count)
    Column(
        modifier = modifier.clearAndSetSemantics { contentDescription = "$digitText: $countText" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
    ) {
        Text(
            text = countText,
            color = text,
            autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 12.sp),
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
        )
        DigitBar(
            share = share,
            visible = count > 0,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .widthIn(max = 24.dp)
                .fillMaxWidth()
                .height(height = 96.dp)
                .background(color = content.copy(alpha = 0.1f), shape = CircleShape),
        )
        Text(text = digitText, color = text, style = MaterialTheme.typography.titleMedium)
    }
}
