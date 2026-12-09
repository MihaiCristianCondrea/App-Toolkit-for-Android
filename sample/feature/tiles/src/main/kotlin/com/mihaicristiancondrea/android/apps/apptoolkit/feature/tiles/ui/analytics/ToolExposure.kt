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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.constants.ToolkitTileCatalogue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.ItemListExposure
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.rememberItemListExposure
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.trackExposure

/**
 * Which tool cards of one workspace people actually saw, reported as `view_item_list` with the
 * workspace as the list: once per card per visit of the workspace, after at least half of the card
 * has stayed on screen for a second. See `rememberItemListExposure`.
 */
@Stable
internal class ToolExposure(
    val exposure: ItemListExposure,
    private val toolOrder: List<String>,
) {
    /** The card of [toolId] as a list item: its position in the workspace and its catalogue section. */
    fun itemOf(toolId: String) = toolItem(
        toolId = toolId,
        sectionId = SECTION_OF_TOOL[toolId],
        index = toolOrder.indexOf(toolId).takeIf { it >= 0 },
    )

    private companion object {
        /** Each tool's catalogue section, such as `sensors` or `chance`. */
        val SECTION_OF_TOOL: Map<String, String> = ToolkitTileCatalogue.CATEGORIES
            .flatMap { category -> category.tiles.map { tile -> tile.id to category.id } }
            .toMap()
    }
}

/** The [ToolExposure] of the workspace around this point, or null outside a workspace, as in a preview. */
internal val LocalToolExposure = staticCompositionLocalOf<ToolExposure?> { null }

/**
 * The [ToolExposure] of [workspace] (`quick_tools`, `measure` or `play`), whose cards are listed
 * in [toolOrder].
 */
@Composable
internal fun rememberToolExposure(workspace: String, toolOrder: List<String>): ToolExposure {
    val exposure: ItemListExposure = rememberItemListExposure(itemListId = workspace)
    return remember(exposure, toolOrder) { ToolExposure(exposure = exposure, toolOrder = toolOrder) }
}

/** Counts this card as [toolId]'s card of [exposure]'s workspace while it is on screen and attaches its semantic tag. */
internal fun Modifier.trackToolExposure(exposure: ToolExposure?, toolId: String): Modifier {
    val tagged = testTag("tool_card_$toolId")
    return if (exposure == null) tagged else tagged.trackExposure(exposure = exposure.exposure, item = exposure.itemOf(toolId))
}
