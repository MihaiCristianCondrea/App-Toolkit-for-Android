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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.contracts.AnalyticsReporter
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalScreenVisit
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.visits.ScreenVisitTracker
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce

/**
 * Which items of one list people actually saw, reported as GA4's recommended `view_item_list`
 * event with an `items` array.
 *
 * Each item the list shows takes `Modifier.trackExposure(exposure, item)`. An item counts as seen
 * once at least half of it has stayed on screen for [SETTLE_MILLIS], so a row a fast scroll passes
 * over does not count. Seen items are sent together, one event for the items that appeared at
 * once, and each item at most once per visit of the screen around it: scrolling back, recomposing,
 * rotating or the screen animating does not send it again. A new visit, such as coming back from
 * another tab or from the background, counts afresh, as `screen_view` does.
 *
 * GA4 reports the items through its built-in item dimensions (item ID, name, category, list), and
 * the Items viewed in list metric counts them, with no custom-dimension setup.
 */
@Stable
class ItemListExposure internal constructor(
    private val itemListId: String,
    private val itemListName: String,
    private val visit: ScreenVisitTracker?,
) {
    /** The items at least half visible now, by item ID. */
    internal val visible = mutableStateMapOf<String, AnalyticsItem>()

    /** The items sent while there is no screen around the list, as in a preview. */
    private val reportedWithoutVisit = mutableSetOf<String>()

    /** Records whether [item] is at least half on screen. */
    internal fun update(item: AnalyticsItem, isVisible: Boolean) {
        if (isVisible) {
            if (visible[item.itemId] != item) visible[item.itemId] = item
        } else {
            visible.remove(item.itemId)
        }
    }

    /** Sends the visible items not yet sent this visit, while the screen is in a visit. */
    internal fun report(items: Collection<AnalyticsItem>, telemetry: AnalyticsReporter) {
        if (visit != null && !visit.inVisit) return
        val reported: MutableSet<String> = visit?.exposedIn(itemListId) ?: reportedWithoutVisit
        val fresh: List<AnalyticsItem> = items
            .filter { item -> item.itemId !in reported }
            .sortedBy { item -> item.index ?: Int.MAX_VALUE }
        if (fresh.isEmpty()) return
        reported += fresh.map { item -> item.itemId }
        telemetry.logEvent(
            AnalyticsEvent(
                name = VIEW_ITEM_LIST,
                params = mapOf(
                    ITEM_LIST_ID to AnalyticsValue.Str(itemListId),
                    ITEM_LIST_NAME to AnalyticsValue.Str(itemListName),
                ),
                items = fresh.map { item -> item.copy(itemListId = itemListId, itemListName = itemListName) },
            ),
        )
    }

    companion object {
        /** How long an item must stay at least half on screen to count as seen. */
        const val SETTLE_MILLIS: Long = 1_000L

        /** The share of an item that must be on screen for it to count as visible. */
        const val MIN_VISIBLE_FRACTION: Float = 0.5f

        private const val VIEW_ITEM_LIST: String = "view_item_list"
        private const val ITEM_LIST_ID: String = "item_list_id"
        private const val ITEM_LIST_NAME: String = "item_list_name"
    }
}

/**
 * The [ItemListExposure] of the list [itemListId] on the screen around it. Its items take
 * `Modifier.trackExposure`. Inside a `ScreenHost`, items count once per visit of that screen;
 * outside one, as in a preview, once while this composition lasts.
 *
 * @param itemListId A stable ID for the list, such as `quick_tools` (`item_list_id`).
 * @param itemListName A readable, untranslated name for it (`item_list_name`); defaults to [itemListId].
 */
@OptIn(FlowPreview::class)
@Composable
fun rememberItemListExposure(itemListId: String, itemListName: String = itemListId): ItemListExposure {
    val telemetry: AnalyticsReporter = LocalTelemetry.current
    val visit: ScreenVisitTracker? = LocalScreenVisit.current
    val exposure: ItemListExposure = remember(itemListId, itemListName, visit) {
        ItemListExposure(itemListId = itemListId, itemListName = itemListName, visit = visit)
    }
    // Restarts when a visit starts, so what is on screen then is reported for the new visit.
    LaunchedEffect(exposure, telemetry, visit?.visitNumber) {
        snapshotFlow { exposure.visible.values.toList() }
            .debounce(ItemListExposure.SETTLE_MILLIS)
            .collect { items -> exposure.report(items, telemetry) }
    }
    return exposure
}
