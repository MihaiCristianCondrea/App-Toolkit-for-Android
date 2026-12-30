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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.styles.HolidayGreetingStyle

/**
 * The two choices on the bottom scrim, as a dialog's buttons: end-aligned, the main one last,
 * moving to a line of their own only when long translations or large fonts leave no room beside
 * each other. The theme's outline colours are replaced with the season's, because the outlined
 * button draws its border from them.
 */
@Composable
internal fun HolidayGreetingActions(
    style: HolidayGreetingStyle,
    compact: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            outline = style.secondaryOutline,
            outlineVariant = style.secondaryOutline,
        ),
    ) {
        CompositionLocalProvider(LocalContentColor provides style.secondaryContent) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0f to style.bottomScrim.copy(alpha = 0f),
                            0.3f to style.bottomScrim.copy(alpha = 0.55f),
                            0.6f to style.bottomScrim.copy(alpha = 0.9f),
                            1f to style.bottomScrim,
                        ),
                    )
                    .padding(
                        start = MaterialTheme.spacing.extraLargeCompact,
                        top = if (compact) MaterialTheme.spacing.extraLarge else MaterialTheme.spacing.extraExtraLargeCompact,
                        end = MaterialTheme.spacing.extraLargeCompact,
                        bottom = if (compact) MaterialTheme.spacing.largeIncreased else MaterialTheme.spacing.extraLargeCompact,
                    ),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            ) {
                GeneralButton(
                    onClick = onDecline,
                    style = GeneralButtonStyle.Outlined,
                    label = stringResource(R.string.holiday_greeting_keep_theme),
                    contentColor = style.secondaryContent,
                )
                GeneralButton(
                    onClick = onAccept,
                    style = GeneralButtonStyle.Filled,
                    label = stringResource(style.accept),
                    containerColor = style.primaryContainer,
                    contentColor = style.primaryContent,
                )
            }
        }
    }
}
