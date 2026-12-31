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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.sections

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.StatusEntranceConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.popEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.riseEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.ExtraSmallVerticalSpacer

/**
 * The top of a `StatusPage`: the illustration, the title and the explanation, entering one after the
 * other.
 *
 * @param illustration Draws the picture. Pass the modifier it receives on; it holds the entrance.
 */
@Composable
fun StatusHero(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    messageMaxLines: Int = Int.MAX_VALUE,
    illustration: @Composable (Modifier) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        illustration(Modifier.popEntrance())
        ExtraSmallVerticalSpacer()
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.riseEntrance(delayMillis = StatusEntranceConstants.TITLE_DELAY_MILLIS),
        )
        ExtraSmallVerticalSpacer()
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = messageMaxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.riseEntrance(delayMillis = StatusEntranceConstants.MESSAGE_DELAY_MILLIS),
        )
    }
}
