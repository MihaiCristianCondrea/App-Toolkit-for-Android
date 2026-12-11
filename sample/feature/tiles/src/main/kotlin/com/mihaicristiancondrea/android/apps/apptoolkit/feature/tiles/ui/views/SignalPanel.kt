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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.icons.ToolSymbols
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

/**
 * The Morse & SOS signal card: one card in two segments, 4 dp apart. The top segment, on the tool's
 * red container, names the signal ([title]) and shows [status]; the bottom one shows the [code] the
 * torch flashes. Their facing corners are small and their outer corners extra large, so the two read
 * as one card.
 *
 * @param status What the torch is doing: ready, or the character flashing now.
 * @param statusDescription What a screen reader announces for [status], such as "Flashing" while the
 * status shows each character in turn, so it is not read out on every character.
 * @param code The code, formatted for display. It wraps between characters.
 */
@Composable
internal fun SignalPanel(
    title: String,
    status: String,
    statusDescription: String,
    code: String,
    modifier: Modifier = Modifier,
) {
    val outer = MaterialTheme.shapes.extraLarge
    val inner = MaterialTheme.shapes.small
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
    ) {
        Surface(
            shape = outer.copy(bottomStart = inner.bottomStart, bottomEnd = inner.bottomEnd),
            color = MaterialTheme.colorScheme.tertiaryContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraSmall),
            ) {
                Icon(
                    imageVector = ToolSymbols.Emergency,
                    contentDescription = null,
                    modifier = Modifier.size(size = MaterialTheme.size.large),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
                Text(
                    text = status,
                    // Only the description is announced, once when it changes, not every flashing character.
                    modifier = Modifier.clearAndSetSemantics {
                        contentDescription = statusDescription
                        liveRegion = LiveRegionMode.Polite
                    },
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = MORSE_LETTER_SPACING),
                    maxLines = 1,
                )
            }
        }
        Surface(
            shape = outer.copy(topStart = inner.topStart, topEnd = inner.topEnd),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Text(
                text = code,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
                style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = MORSE_LETTER_SPACING),
                textAlign = TextAlign.Center,
                // An empty message keeps the segment's height, so the controls below do not move.
                minLines = 1,
            )
        }
    }
}

/** Opens up dots and dashes so each symbol, and each gap between them, is easy to count. */
private val MORSE_LETTER_SPACING = 1.5.sp
