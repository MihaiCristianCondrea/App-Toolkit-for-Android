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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing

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
 * @param revealFooter Scrolls the footer section itself into view, wherever it sits, then calls
 * [onFooterRevealed] so the caller can clear the request.
 */
@Composable
internal fun ToolWorkspace(
    padding: PaddingValues,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null,
    revealFooter: Boolean = false,
    onFooterRevealed: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val footerRequester: BringIntoViewRequester = remember { BringIntoViewRequester() }
    val currentOnFooterRevealed: () -> Unit by rememberUpdatedState(newValue = onFooterRevealed)
    LaunchedEffect(revealFooter, footer != null) {
        if (revealFooter && footer != null) {
            footerRequester.bringIntoView()
            currentOnFooterRevealed()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(padding)
            .navigationBarsPadding()
            .padding(top = MaterialTheme.spacing.small, bottom = MaterialTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraLargeCompact),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraLargeCompact),
            content = content,
        )
        if (footer != null) {
            Box(modifier = Modifier.bringIntoViewRequester(bringIntoViewRequester = footerRequester)) {
                footer()
            }
        }
    }
}
