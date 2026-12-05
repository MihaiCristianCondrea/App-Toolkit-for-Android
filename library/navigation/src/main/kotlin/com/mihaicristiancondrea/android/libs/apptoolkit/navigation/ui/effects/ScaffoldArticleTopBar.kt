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

package com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.painter.Painter
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalArticleTopBarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.extensions.readingProgress

/**
 * Turns the app bar of the scaffold around this screen into an article bar, as news apps draw over
 * a story: at first only the navigation and actions; once [compact], the [title] after an optional
 * [brand]; and, with [progress], a thin line along the bar's bottom edge showing how much has been
 * read. It follows the screen's state, since this is called from the screen, and leaves with it.
 *
 * ```
 * val listState = rememberLazyListState()
 * ScaffoldArticleTopBar(
 *     title = article.title,
 *     compact = { listState.firstVisibleItemIndex > 0 },
 *     progress = listState::readingProgress,
 *     brand = painterResource(R.drawable.publisher_logo),
 * )
 * ```
 *
 * A large bar is drawn small while the article is declared, a hidden one stays hidden, and a search
 * field in the bar takes the title's place. Outside a Toolkit scaffold it does nothing.
 *
 * @param compact Whether the article's own header has scrolled away. Read while drawing the bar, so
 * pass a lambda over the scroll state rather than a value, and the screen does not recompose as it
 * scrolls.
 * @param progress How much has been read, from 0 to 1; values outside it are clamped. Null draws no
 * line. See [readingProgress] for scroll states.
 * @param brand Drawn before the title at the title's height, keeping its own colours, so a
 * multicoloured logo or a vector drawable works. Null draws nothing and leaves no gap.
 * @param brandContentDescription What a screen reader says for [brand]; null for none.
 */
@Composable
fun ScaffoldArticleTopBar(
    title: String,
    compact: () -> Boolean,
    progress: (() -> Float)? = null,
    brand: Painter? = null,
    brandContentDescription: String? = null,
) {
    val host = LocalArticleTopBarHost.current ?: return
    val owner = remember { Any() }
    SideEffect { host.set(owner, title, compact, progress, brand, brandContentDescription) }
    DisposableEffect(host) { onDispose { host.clear(owner) } }
}
