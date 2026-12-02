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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.styles.HolidayGreetingStyle

/**
 * The title and message on the top scrim. The scrim eases out over its lower part, so it melts into
 * the illustration without a visible edge.
 */
@Composable
internal fun HolidayGreetingHeader(style: HolidayGreetingStyle, title: String, compact: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to style.topScrim,
                    0.5f to style.topScrim.copy(alpha = 0.92f),
                    0.7f to style.topScrim.copy(alpha = 0.6f),
                    0.85f to style.topScrim.copy(alpha = 0.25f),
                    1f to style.topScrim.copy(alpha = 0f),
                ),
            )
            .padding(
                start = MaterialTheme.spacing.extraLargeCompact,
                top = if (compact) MaterialTheme.spacing.largeIncreased else MaterialTheme.spacing.extraLarge,
                end = MaterialTheme.spacing.extraLargeCompact,
                bottom = if (compact) MaterialTheme.spacing.extraLarge else MaterialTheme.spacing.extraExtraLarge,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            color = style.titleColor,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(style.message),
            color = style.messageColor,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}
