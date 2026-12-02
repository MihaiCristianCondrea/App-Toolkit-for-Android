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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.HolidaySeason
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.elevation.elevation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.mappers.toHolidayGreetingStyle

/**
 * Greets a holiday and offers its theme for the length of the holiday.
 *
 * A floating card with the season's illustration as its whole background: the title and message
 * over a scrim at the top, the illustration in the middle, and the two choices over a scrim at the
 * bottom. Its colours are the season's own, whatever theme the app wears, so the art and the text
 * over it look the same, and stay readable, in light and dark mode.
 *
 * The filled button takes the holiday theme; the outlined one, back, and a tap outside the card
 * keep the current theme, since nothing was confirmed. The window spans the screen, because the card
 * sizes itself from it and a tap beside the card has to reach [HolidayGreetingContent] rather than
 * the platform's outside check.
 *
 * @param onAnswer Called once with whether the holiday theme should be applied.
 */
@Composable
fun HolidayGreetingDialog(
    season: HolidaySeason,
    onAnswer: (useHolidayTheme: Boolean) -> Unit,
) {
    val answer = rememberSingleAnswer(onAnswer)
    Dialog(
        onDismissRequest = { answer(false) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        HolidayGreetingContent(season = season, onAnswer = answer)
    }
}

/**
 * The greeting inside its window: the card centred, and the space around it, which declines the
 * theme when tapped. Sized from the space it is given, so previews and tests render it without a
 * dialog window.
 *
 * The space around the card takes a tap gesture rather than a click, so TalkBack does not announce
 * it as a button; back dismisses the dialog instead. Taps on the card stay on it. In a short window,
 * such as a phone on its side, spacing tightens and less of the scene is kept clear so both choices
 * fit; with large fonts the card keeps its full height and scrolls. Below the illustration the card
 * continues the art's bottom edge colour.
 */
@Composable
internal fun HolidayGreetingContent(
    season: HolidaySeason,
    onAnswer: (useHolidayTheme: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = remember(season) { season.toHolidayGreetingStyle() }
    val currentOnAnswer by rememberUpdatedState(onAnswer)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { currentOnAnswer(false) } }
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        // The card is 280 to 400 dp wide and at least 240 dp tall, or fills a smaller window. It
        // prefers 65% of the window's height, up to 500 dp, and lays out compactly under 420 dp.
        val windowMargin: Dp = MaterialTheme.spacing.extraExtraLargeCompact
        val cardWidth: Dp = min(maxWidth - windowMargin, 400.dp).coerceAtLeast(min(maxWidth, 280.dp))
        val maxCardHeight: Dp = (maxHeight - windowMargin).coerceAtLeast(min(maxHeight, 240.dp))
        val preferredHeight: Dp = min(min(maxHeight * 0.65f, 500.dp), maxCardHeight)
        val compact: Boolean = maxCardHeight < 420.dp
        val title = stringResource(style.title)
        val cardShape = MaterialTheme.shapes.extraLarge
        Box(
            modifier = Modifier
                .width(cardWidth)
                .heightIn(max = maxCardHeight)
                .shadow(elevation = MaterialTheme.elevation.level4, shape = cardShape)
                .clip(cardShape)
                .background(style.bottomEdge)
                .pointerInput(Unit) { detectTapGestures { } }
                .semantics { paneTitle = title }
                .verticalScroll(rememberScrollState()),
        ) {
            HolidayGreetingLayout(
                style = style,
                preferredHeight = preferredHeight,
                // In a short window the choices matter more than the whole of the art.
                minVisibleArt = if (compact) 0.3f else 0.55f,
                header = { HolidayGreetingHeader(style = style, title = title, compact = compact) },
                actions = {
                    HolidayGreetingActions(
                        style = style,
                        compact = compact,
                        onAccept = { currentOnAnswer(true) },
                        onDecline = { currentOnAnswer(false) },
                    )
                },
            )
        }
    }
}

/**
 * Wraps [onAnswer] so only the first answer counts: a tap that lands while the dialog closes, or
 * back pressed right after a button, would otherwise answer twice.
 */
@Composable
private fun rememberSingleAnswer(onAnswer: (Boolean) -> Unit): (Boolean) -> Unit {
    val currentOnAnswer by rememberUpdatedState(onAnswer)
    return remember {
        var answered = false
        { useHolidayTheme: Boolean ->
            if (!answered) {
                answered = true
                currentOnAnswer(useHolidayTheme)
            }
        }
    }
}
