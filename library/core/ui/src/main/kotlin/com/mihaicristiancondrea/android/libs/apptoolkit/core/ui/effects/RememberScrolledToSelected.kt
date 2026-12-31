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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * A row state that opens with [selectedIndex] in view and then centers it, once, so a later pick
 * never scrolls the row under the finger. It waits for the row's first layout, which may be on a
 * pager page that is not composed yet. A negative [selectedIndex] leaves the row at its start.
 */
@Composable
internal fun rememberScrolledToSelected(selectedIndex: Int): LazyListState {
    val state: LazyListState = rememberLazyListState(
        initialFirstVisibleItemIndex = selectedIndex.coerceAtLeast(0),
    )
    var centered: Boolean by rememberSaveable { mutableStateOf(selectedIndex < 0) }
    LaunchedEffect(state) {
        if (centered) return@LaunchedEffect
        val item = snapshotFlow {
            state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
        }.filterNotNull().first()
        val layoutInfo = state.layoutInfo
        val center = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
        state.scrollBy(item.offset + item.size / 2f - center)
        centered = true
    }
    return state
}
