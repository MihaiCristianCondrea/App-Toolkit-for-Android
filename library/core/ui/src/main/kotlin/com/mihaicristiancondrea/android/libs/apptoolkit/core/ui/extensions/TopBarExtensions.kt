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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.snapshotFlow
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.chrome.TopBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.states.ArticleTopBarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.FrameTint
import kotlinx.coroutines.flow.first

/**
 * How far the navigation's shared colour should follow this bar, the way Material tints the bar
 * itself: a large bar blends as it collapses, the others switch once content scrolls under them.
 * Read it inside `FollowScrollWithFrameTint`.
 */
@OptIn(ExperimentalMaterial3Api::class)
fun TopAppBarScrollBehavior.frameTint(style: TopBarStyle): FrameTint = when {
    style.isLarge -> FrameTint(amount = state.collapsedFraction, snap = true)
    state.overlappedFraction > 0.01f -> FrameTint.Full
    else -> FrameTint.None
}

/**
 * Moves the bar back to where a newly opened destination starts: fully expanded, or fully
 * collapsed once the bar has measured how far it can collapse.
 */
@OptIn(ExperimentalMaterial3Api::class)
suspend fun TopAppBarScrollBehavior.resetTo(collapsed: Boolean) {
    state.contentOffset = 0f
    if (!collapsed) {
        state.heightOffset = 0f
        return
    }
    // The limit is unknown, a huge negative number, until the bar has been laid out once.
    val limit = snapshotFlow { state.heightOffsetLimit }.first { it < 0f && it > -Float.MAX_VALUE }
    state.heightOffset = limit
}

/**
 * Uses a small bar while an article bar is declared. A large bar would show a second, expanded
 * title above the article's own header.
 */
fun TopBarStyle.forArticle(article: ArticleTopBarHost?): TopBarStyle =
    if (isLarge && article?.isDeclared == true) TopBarStyle.Small else this
