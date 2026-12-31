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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScrollModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.platform.InspectorInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.entrance.ScrollWatcher

/**
 * Keeps the entrances of this list, or of the lists in it, to what shows when it opens. An element
 * with [animateVisibility] that a scroll brings in, along the list or along a row in it, is already
 * in place.
 *
 * Meant for a sheet or a dialog. It draws in a window of its own, so the screen under it cannot
 * tell its scrolls from its opening, and every element scrolled in would play the whole entrance.
 *
 * ```kotlin
 * ModalBottomSheet(onDismissRequest = onClose) {
 *     LazyColumn(modifier = Modifier.stillWhileScrolling()) {
 *         items(rows) { row -> RowCard(row, modifier = Modifier.animateVisibility()) }
 *     }
 * }
 * ```
 */
fun Modifier.stillWhileScrolling(): Modifier = this then StillWhileScrollingElement

private data object StillWhileScrollingElement : ModifierNodeElement<StillWhileScrollingNode>() {
    override fun create() = StillWhileScrollingNode()

    override fun update(node: StillWhileScrollingNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "stillWhileScrolling"
    }
}

/** What an entering element looks up to know whether a scroll brought it in. */
internal class StillWhileScrollingNode : DelegatingNode(), TraversableNode {

    private val scrollWatcher = ScrollWatcher()

    override val traverseKey: Any = StillWhileScrollingNode::class

    val isScrolling: Boolean get() = scrollWatcher.isScrolling()

    init {
        delegate(nestedScrollModifierNode(connection = scrollWatcher, dispatcher = null))
    }
}
