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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * A tab's scrolling body. The viewport extends edge-to-edge so cards scroll behind the bottom bar,
 * banner, player and transparent system navigation bar, while [padding] reserves space inside the
 * scrollable content so the last card can still scroll clear of them.
 *
 * The bottom bar hides on scroll and takes the system navigation bar's inset with it, so while it
 * is hidden [padding] no longer covers the gesture or button bar. The shell consumes what its
 * padding covers, so `navigationBarsPadding` adds only the part of the system bar left uncovered:
 * nothing while the bottom bar shows, the whole bar once it has gone.
 *
 * @param footer Host content after the sections, such as Quick Tools' More apps section.
 * @param revealFooterRequest Non-zero request token that scrolls the footer section into view once
 * its content is available and laid out, then passes the handled token to [onFooterRevealed].
 * @param footerAvailable Whether [footer] can render content: `null` while still loading, `true`
 * when ready to lay out, and `false` when unavailable so the request clears without scrolling.
 */
@Composable
internal fun ToolWorkspace(
    padding: PaddingValues,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null,
    revealFooterRequest: Int = 0,
    footerAvailable: Boolean? = footer != null,
    onFooterRevealed: (Int) -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    val currentOnFooterRevealed: (Int) -> Unit by rememberUpdatedState(newValue = onFooterRevealed)
    val currentFooterAvailable: Boolean? by rememberUpdatedState(newValue = footerAvailable)
    var footerTop by remember { mutableIntStateOf(value = 0) }
    var footerHeight by remember { mutableIntStateOf(value = 0) }
    var footerAnchorToken by remember { mutableIntStateOf(value = 0) }

    LaunchedEffect(revealFooterRequest, footer != null) {
        if (revealFooterRequest <= 0 || footer == null) return@LaunchedEffect
        val shouldReveal = snapshotFlow {
            when (currentFooterAvailable) {
                null -> null
                false -> false
                true -> if (scrollState.maxValue != Int.MAX_VALUE && footerHeight > 0) true else null
            }
        }.first { it != null }
        if (shouldReveal == true) {
            withFrameNanos { }
            val target = minOf(scrollState.maxValue, footerTop)
            try {
                scrollState.animateScrollTo(value = target)
                footerAnchorToken += 1
            } catch (cancellation: CancellationException) {
                if (!currentCoroutineContext().isActive) throw cancellation
            }
        }
        currentOnFooterRevealed(revealFooterRequest)
    }

    // Keep the revealed footer in view if async content above it (such as a native ad) expands
    // after the reveal finishes, stopping as soon as the user drags or scrolls away.
    LaunchedEffect(footerAnchorToken, footer != null) {
        if (footerAnchorToken == 0 || footer == null) return@LaunchedEffect
        var anchoredScroll = scrollState.value
        var anchoredMaxValue = scrollState.maxValue
        launch {
            scrollState.interactionSource.interactions.collect { interaction ->
                if (interaction is DragInteraction.Start) {
                    footerAnchorToken = 0
                }
            }
        }
        snapshotFlow { Triple(first = scrollState.value, second = scrollState.maxValue, third = footerTop) }
            .collect { (currentScroll, maxValue, currentFooterTop) ->
                val expectedScroll = anchoredScroll.coerceAtMost(maximumValue = maxValue)
                if (currentScroll != expectedScroll) {
                    footerAnchorToken = 0
                    return@collect
                }
                if (maxValue > anchoredMaxValue && currentFooterAvailable == true && footerHeight > 0) {
                    val target = minOf(maxValue, currentFooterTop)
                    if (target > currentScroll) {
                        scrollState.scrollTo(value = target)
                    }
                    anchoredScroll = scrollState.value
                    anchoredMaxValue = scrollState.maxValue
                } else {
                    anchoredScroll = currentScroll
                    anchoredMaxValue = maxValue
                }
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(state = scrollState)
            .padding(paddingValues = padding)
            .navigationBarsPadding()
            .padding(top = MaterialTheme.spacing.small, bottom = MaterialTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraLargeCompact),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.extraLargeCompact),
            content = content,
        )
        if (footer != null) {
            Box(
                modifier = Modifier.onPlaced { coordinates ->
                    footerTop = coordinates.positionInParent().y.roundToInt()
                    footerHeight = coordinates.size.height
                },
            ) {
                footer()
            }
        }
    }
}
